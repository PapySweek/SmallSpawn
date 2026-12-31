// Starts a real Paper server with the built jar and checks the plugin.
// Usage: node run.mjs <minecraft version> <plugin jar> <bot|boot>
import { spawn } from 'node:child_process'
import fs from 'node:fs'
import path from 'node:path'
import { setTimeout as sleep } from 'node:timers/promises'

const [version, jar, mode] = process.argv.slice(2)
const dir = path.resolve('run', version)
const spawnFile = path.join(dir, 'plugins/SmallSpawn/spawn.yml')
const UA = { 'User-Agent': 'SmallSpawn-CI (https://github.com/PapySweek/SmallSpawn)' }

fs.rmSync(dir, { recursive: true, force: true })
fs.mkdirSync(path.join(dir, 'plugins'), { recursive: true })
fs.copyFileSync(jar, path.join(dir, 'plugins/SmallSpawn.jar'))
fs.writeFileSync(path.join(dir, 'eula.txt'), 'eula=true\n')
fs.writeFileSync(path.join(dir, 'server.properties'),
  'online-mode=false\nspawn-protection=0\ndifficulty=peaceful\nview-distance=4\nlevel-seed=1\nallow-flight=true\n')

const res = await fetch(`https://fill.papermc.io/v3/projects/paper/versions/${version}/builds`, { headers: UA })
if (!res.ok) throw new Error(`Paper API: ${res.status}`)
const builds = await res.json()
const build = builds.find(b => b.channel === 'STABLE') ?? builds[0]
console.log(`Paper ${version} build ${build.id} (${build.channel})`)
const dl = await fetch(build.downloads['server:default'].url, { headers: UA })
fs.writeFileSync(path.join(dir, 'paper.jar'), Buffer.from(await dl.arrayBuffer()))

let log = ''
let server
const start = async () => {
  server = spawn('java', ['-Xmx2G', '-jar', 'paper.jar', 'nogui'], { cwd: dir })
  for (const s of [server.stdout, server.stderr]) s.on('data', d => { log += d; process.stdout.write(d) })
  await until(() => log.includes('Done ('), 'server start', 240)
}
const stop = async () => {
  const closed = new Promise(r => server.once('close', r))
  cmd('stop')
  await closed
}
const cmd = c => server.stdin.write(c + '\n')
async function until (test, what, seconds = 15) {
  for (let i = 0; i < seconds * 10; i++) {
    if (test()) return console.log(`PASS ${what}`)
    await sleep(100)
  }
  throw new Error(`FAIL ${what}`)
}

const yaml = (world, message) => `spawn:
  world: ${world}
  x: 100.5
  y: 101.0
  z: 100.5
  yaw: 90.0
  pitch: 0.0
messages:
  teleportedSpawn: '${message}'
  definedSpawn: '&6defined'
`

try {
  await start()
  await until(() => fs.existsSync(spawnFile), 'spawn.yml created')
  cmd('spawn')
  await until(() => log.includes('Only players can do this'), 'console is refused')

  if (mode === 'bot') {
    const { default: mineflayer } = await import('mineflayer')
    cmd('forceload add 80 80 140 140')
    await sleep(3000)
    cmd('fill 90 100 90 130 100 130 minecraft:stone')
    cmd('fill 90 101 90 130 104 130 minecraft:air')
    cmd('setblock 105 101 100 minecraft:white_bed[facing=east,part=foot]')
    cmd('setblock 106 101 100 minecraft:white_bed[facing=east,part=head]')
    cmd('time set day')
    // Same format as 1.x: no respawn section, to check upgrades.
    fs.writeFileSync(spawnFile, yaml('world', '&6hello'))

    const bot = mineflayer.createBot({ host: '127.0.0.1', username: 'Tester', version, auth: 'offline' })
    const chat = []
    bot.on('messagestr', m => chat.push(m))
    bot.on('error', e => console.log('bot error', e))
    bot.on('kicked', r => console.log('kicked', r))
    let spawns = 0
    bot.on('spawn', () => spawns++)
    const near = (x, z, d = 1) => () => bot.entity && Math.hypot(bot.entity.position.x - x, bot.entity.position.z - z) < d
    const die = async () => {
      const before = spawns
      cmd('kill Tester')
      await until(() => spawns > before, 'respawned', 20)
      await sleep(1000)
    }

    await until(() => spawns > 0, 'bot joined', 60)
    await until(near(100.5, 100.5), 'first join goes to the spawn')

    cmd('minecraft:tp Tester 120.5 101 120.5')
    await until(near(120.5, 120.5), 'moved away')
    const saved = fs.readFileSync(spawnFile, 'utf8')
    bot.chat('/setspawn')
    await sleep(1500)
    if (fs.readFileSync(spawnFile, 'utf8') !== saved) throw new Error('FAIL /setspawn worked without permission')
    console.log('PASS /setspawn refused without permission')
    bot.chat('/spawn')
    await until(near(100.5, 100.5), '/spawn works without permission')
    await until(() => chat.includes('hello'), 'spawn message')

    cmd('op Tester')
    cmd('minecraft:tp Tester 120.5 101 120.5')
    await until(near(120.5, 120.5), 'moved away')
    // Edit by hand while running: /setspawn must keep it.
    fs.writeFileSync(spawnFile, yaml('world', '&6edited by hand'))
    bot.chat('/smallspawn:setspawn')
    await until(() => chat.includes('defined'), '/smallspawn:setspawn works')
    await until(() => fs.readFileSync(spawnFile, 'utf8').includes('edited by hand'), 'manual edit kept')
    cmd('minecraft:tp Tester 95.5 101 95.5')
    await until(near(95.5, 95.5), 'moved away')
    bot.chat('/spawn')
    await until(near(120.5, 120.5), '/spawn uses the new point')
    await until(() => chat.includes('edited by hand'), 'edited message used')

    await die()
    await until(near(120.5, 120.5), 'death without bed goes to the spawn')

    cmd('minecraft:tp Tester 105.5 101 102')
    await until(near(105.5, 102), 'next to the bed')
    await sleep(1500)
    const bed = bot.blockAt(bot.entity.position.offset(0, 0, -2).floored())
    console.log('bed block:', bed?.name)
    await bot.activateBlock(bed)
    await sleep(1500)
    await die()
    await until(near(105.5, 100.5, 5), 'death with a bed goes to the bed')

    fs.appendFileSync(spawnFile, 'respawn:\n  useBed: false\n')
    await die()
    await until(near(120.5, 120.5), 'useBed: false goes to the spawn')

    fs.writeFileSync(spawnFile, yaml('missing_world', '&6x'))
    bot.chat('/spawn')
    await until(() => chat.some(m => m.includes('not available')), 'missing world is handled')
    await die()
    await until(() => bot.health > 0, 'death with a missing world is handled')

    const broken = 'spawn: [broken\n'
    fs.writeFileSync(spawnFile, broken)
    bot.chat('/setspawn')
    await until(() => chat.some(m => m.includes('could not be saved')), 'broken file is reported')
    if (fs.readFileSync(spawnFile, 'utf8') !== broken) throw new Error('FAIL broken file was overwritten')
    console.log('PASS broken file is not overwritten')
    bot.quit()
  }

  await stop()
  const bad = log.split('\n').filter(l => /Could not load.*SmallSpawn|Error occurred while enabling SmallSpawn|Could not pass event \w+ to SmallSpawn|Unhandled exception executing command.*SmallSpawn/i.test(l))
  if (bad.length) throw new Error('FAIL errors in log:\n' + bad.join('\n'))
  console.log(`ALL PASS on Paper ${version}`)
  process.exit(0)
} catch (e) {
  console.error(e)
  server?.kill('SIGKILL')
  process.exit(1)
}
