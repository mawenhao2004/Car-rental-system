import fs from 'node:fs'
import path from 'node:path'
import { fileURLToPath } from 'node:url'

const __filename = fileURLToPath(import.meta.url)
const __dirname = path.dirname(__filename)
const webRoot = path.resolve(__dirname, '..')
const repoRoot = path.resolve(webRoot, '..')
const serverDir = 'r304-car-rental-server'

const appYmlPath = path.join(repoRoot, serverDir, 'src', 'main', 'resources', 'application.yml')
const webPackagePath = path.join(webRoot, 'package.json')

function nextPatchVersion(versionText) {
  const match = String(versionText || '').match(/^v?(\d+)\.(\d+)\.(\d+)$/)
  if (!match) {
    throw new Error(`Invalid version format: ${versionText}`)
  }
  let major = Number(match[1])
  let minor = Number(match[2])
  let patch = Number(match[3]) + 1
  const rollover = 999

  if (patch > rollover) {
    patch = 0
    minor += 1
  }
  if (minor > rollover) {
    minor = 0
    major += 1
  }
  return {
    withV: `v${major}.${minor}.${patch}`,
    noV: `${major}.${minor}.${patch}`
  }
}

function bumpApplicationYml() {
  const original = fs.readFileSync(appYmlPath, 'utf8')
  const lineRegex = /^(\s*version:\s*)(v?\d+\.\d+\.\d+)\s*$/m
  const matched = original.match(lineRegex)
  if (!matched) {
    throw new Error(`Cannot find r304.system.version in ${appYmlPath}`)
  }
  const current = matched[2]
  const next = nextPatchVersion(current)
  const updated = original.replace(lineRegex, `$1${next.withV}`)
  fs.writeFileSync(appYmlPath, updated, 'utf8')
  return next
}

function updateWebPackage(versionNoV) {
  const packageJson = JSON.parse(fs.readFileSync(webPackagePath, 'utf8'))
  packageJson.version = versionNoV
  fs.writeFileSync(webPackagePath, `${JSON.stringify(packageJson, null, 2)}\n`, 'utf8')
}

const next = bumpApplicationYml()
updateWebPackage(next.noV)

process.stdout.write(`Version bumped to ${next.withV}\n`)
