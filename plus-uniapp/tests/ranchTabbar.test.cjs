// 验证像素草原自定义底部导航栏模块的槽位排布、徽标格式化、状态提示和昼夜主题逻辑。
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

const ranchTabbar = loadTsModule('../src/utils/ranchTabbar.ts')
const ranchMood = loadTsModule('../src/utils/ranchMood.ts')

const SAMPLE_TABS = [
  { key: 'grassland', title: '草原', pixelIcon: ranchMood.RANCH_ICONS.grassland, featured: true },
  { key: 'log', title: '牧场志', pixelIcon: ranchMood.RANCH_ICONS.calendarCheck },
  { key: 'mine', title: '我的', pixelIcon: ranchMood.RANCH_ICONS.workBadge },
]

test('hero-center 排版将草原主入口排布到中间并保持原 store 索引映射不变', () => {
  const slots = ranchTabbar.buildRanchTabSlots(SAMPLE_TABS, 'hero-center')
  assert.equal(slots.length, 3)
  assert.equal(slots[0].slotKey, 'log')
  assert.equal(slots[0].tabIndex, 1)
  assert.equal(slots[0].isHero, false)

  assert.equal(slots[1].slotKey, 'grassland')
  assert.equal(slots[1].tabIndex, 0)
  assert.equal(slots[1].isHero, true)

  assert.equal(slots[2].slotKey, 'mine')
  assert.equal(slots[2].tabIndex, 2)
  assert.equal(slots[2].isHero, false)

  // 验证底部滑动指示器在 hero-center 模式下的视觉索引映射
  assert.equal(ranchTabbar.getActiveVisualSlotIndex(slots, 1), 0)
  assert.equal(ranchTabbar.getActiveVisualSlotIndex(slots, 0), 1)
  assert.equal(ranchTabbar.getActiveVisualSlotIndex(slots, 2), 2)
  assert.equal(ranchTabbar.getActiveVisualSlotIndex(slots, 99), 0)
})

test('standard 排版保持原始顺序且不启用中心凸起态', () => {
  const slots = ranchTabbar.buildRanchTabSlots(SAMPLE_TABS, 'standard')
  assert.deepEqual(
    slots.map((s) => ({ key: s.slotKey, index: s.tabIndex, hero: s.isHero })),
    [
      { key: 'grassland', index: 0, hero: false },
      { key: 'log', index: 1, hero: false },
      { key: 'mine', index: 2, hero: false },
    ],
  )
})

test('徽标格式化正确处理 0、小数、上限溢出与字符串值', () => {
  assert.equal(ranchTabbar.formatTabBadge(0), '')
  assert.equal(ranchTabbar.formatTabBadge(-3), '')
  assert.equal(ranchTabbar.formatTabBadge(undefined), '')
  assert.equal(ranchTabbar.formatTabBadge(5), '5')
  assert.equal(ranchTabbar.formatTabBadge(99), '99')
  assert.equal(ranchTabbar.formatTabBadge(120), '99+')
  assert.equal(ranchTabbar.formatTabBadge(12, 9), '9+')
  assert.equal(ranchTabbar.formatTabBadge('NEW'), 'NEW')
})

test('草原中心徽章状态提示随登录态、打卡态与连打天数准确切换', () => {
  assert.deepEqual(
    { ...ranchTabbar.getGrasslandStatusPill({ isLoggedIn: false, checkedIn: false, streakDays: 0 }) },
    { visible: true, label: '去登录', tone: 'guest' },
  )
  assert.deepEqual(
    { ...ranchTabbar.getGrasslandStatusPill({ isLoggedIn: true, checkedIn: false, streakDays: 0 }) },
    { visible: true, label: '待上工', tone: 'pending' },
  )
  assert.deepEqual(
    { ...ranchTabbar.getGrasslandStatusPill({ isLoggedIn: true, checkedIn: true, streakDays: 1 }) },
    { visible: true, label: '已上工', tone: 'checked' },
  )
  assert.deepEqual(
    { ...ranchTabbar.getGrasslandStatusPill({ isLoggedIn: true, checkedIn: true, streakDays: 7 }) },
    { visible: true, label: '连7天', tone: 'checked' },
  )
})

test('导航栏主题在草原首页跟随昼夜切换，在羊皮纸子页保持统一融底', () => {
  assert.equal(ranchTabbar.getRanchTabbarTheme('night', true).modeClass, 'night')
  assert.equal(ranchTabbar.getRanchTabbarTheme('dusk', true).modeClass, 'dusk')
  assert.equal(ranchTabbar.getRanchTabbarTheme('dawn', true).modeClass, 'dawn')
  assert.equal(ranchTabbar.getRanchTabbarTheme('day', true).modeClass, 'day')
  assert.equal(ranchTabbar.getRanchTabbarTheme('night', false).modeClass, 'parchment')
})
