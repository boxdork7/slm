// 验证精灵切帧引擎、工位状态映射和上海时区天色氛围计算。
const assert = require('node:assert/strict')
const { readFileSync } = require('node:fs')
const path = require('node:path')
const { test } = require('node:test')
const vm = require('node:vm')
const ts = require('typescript')

function loadTsModule(relativePath) {
  const source = readFileSync(path.join(__dirname, relativePath), 'utf8')
  const compiled = ts.transpileModule(source, {
    compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2020 },
  }).outputText
  const context = { exports: {} }
  vm.runInNewContext(compiled, context)
  return context.exports
}

const spriteEngine = loadTsModule('../src/utils/ranchSpriteEngine.ts')
const ranchMood = loadTsModule('../src/utils/ranchMood.ts')

test('标准 3x2 精灵图走纯 CSS 预置关键帧且支持负延迟起始偏移', () => {
  const spec = spriteEngine.buildSpriteAnimationSpec({
    frameColumns: 3,
    frameRows: 2,
    frameInterval: 280,
    frameOffset: 4,
  })
  assert.equal(spec.presetName, 'ranch-sprite-3x2')
  assert.equal(spec.frameCount, 6)
  assert.equal(spec.cycleDurationMs, 1680)
  assert.equal(spec.initialDelayMs, -1120)
})

test('非常规网格安全回退到坐标位移计算', () => {
  const spec = spriteEngine.buildSpriteAnimationSpec({
    frameColumns: 5,
    frameRows: 3,
    frameInterval: 200,
    frameOffset: 7,
  })
  assert.equal(spec.presetName, null)
  const pos = spriteEngine.getSpriteFrameTranslate(spec, 100, 7)
  assert.equal(pos.x, -200)
  assert.equal(pos.y, -100)
})

test('工位状态和勋章图标映射完整且具备兜底', () => {
  assert.equal(ranchMood.RANCH_MOODS.length, 8)
  assert.equal(ranchMood.getMoodMeta('moyu').label, '快乐摸鱼')
  assert.equal(ranchMood.getMoodMeta('unknown').code, 'work')
  assert.equal(ranchMood.getBadgeIconPath('heart'), '/static/images/pixel-ranch/icons/heart-pat.png')
})

test('按上海时区准确切换晨光、晴空、晚霞与星夜氛围', () => {
  // UTC 23:00 = 上海 07:00 -> dawn
  assert.equal(ranchMood.getRanchAtmosphere(new Date('2026-12-07T23:00:00Z')).period, 'dawn')
  // UTC 04:00 = 上海 12:00 -> day
  assert.equal(ranchMood.getRanchAtmosphere(new Date('2026-12-08T04:00:00Z')).period, 'day')
  // UTC 10:00 = 上海 18:00 -> dusk
  assert.equal(ranchMood.getRanchAtmosphere(new Date('2026-12-08T10:00:00Z')).period, 'dusk')
  // UTC 14:00 = 上海 22:00 -> night
  const night = ranchMood.getRanchAtmosphere(new Date('2026-12-08T14:00:00Z'))
  assert.equal(night.period, 'night')
  assert.equal(night.showStars, true)
})
