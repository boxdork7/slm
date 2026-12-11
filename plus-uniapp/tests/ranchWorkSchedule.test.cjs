// 验证上下班时间校验、班次倒计时、跨日夜班、下班温柔提醒触发条件与文案生成。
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

const workSchedule = loadTsModule('../src/utils/ranchWorkSchedule.ts')
const ranchTabbar = loadTsModule('../src/utils/ranchTabbar.ts')

test('上下班时间校验拦截非法格式和相同起止时间，支持正常班与跨日夜班时长计算', () => {
  assert.equal(workSchedule.isValidWorkSchedule('09:00', '18:00'), true)
  assert.equal(workSchedule.isValidWorkSchedule('22:00', '06:00'), true)
  assert.equal(workSchedule.isValidWorkSchedule('09:00', '09:00'), false)
  assert.equal(workSchedule.isValidWorkSchedule('25:00', '18:00'), false)
  assert.equal(workSchedule.formatWorkScheduleSummary('09:00', '18:00'), '班次 9小时')
  assert.equal(workSchedule.formatWorkScheduleSummary('09:30', '18:00'), '班次 8小时30分')
  assert.equal(workSchedule.formatWorkScheduleSummary('22:00', '06:00'), '次日下班 · 班次 8小时')
})

test('正常日班按上海时区准确区分工作中、到点下班与已下班打卡状态', () => {
  // 2026-12-11 16:45 上海时间 = UTC 08:45 -> 距 18:00 还有 1小时15分
  const working = workSchedule.evaluateWorkShift({
    checkedIn: true,
    checkedOut: false,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 09:00:00',
    workStartTime: '09:00',
    workEndTime: '18:00',
    workScheduleConfigured: true,
    now: new Date('2026-12-11T08:45:00Z'),
  })
  assert.equal(working.phase, 'working')
  assert.equal(working.remainingMinutes, 75)
  assert.equal(working.statusText, '距下班 1小时15分')

  // 2026-12-11 18:20 上海时间 = UTC 10:20 -> 已到下班时间并加班 20 分钟
  const due = workSchedule.evaluateWorkShift({
    checkedIn: true,
    checkedOut: false,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 09:00:00',
    workStartTime: '09:00',
    workEndTime: '18:00',
    workScheduleConfigured: true,
    now: new Date('2026-12-11T10:20:00Z'),
  })
  assert.equal(due.phase, 'off_work_due')
  assert.equal(due.overtimeMinutes, 20)

  // 已打下班卡：09:02 - 18:05 = 9小时3分
  const done = workSchedule.evaluateWorkShift({
    checkedIn: true,
    checkedOut: true,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 09:02:00',
    checkOutTime: '2026-12-11 18:05:00',
    workStartTime: '09:00',
    workEndTime: '18:00',
    workScheduleConfigured: true,
    now: new Date('2026-12-11T10:10:00Z'),
  })
  assert.equal(done.phase, 'checked_out')
  assert.equal(done.statusText, '今日 18:05 已下班')
  assert.equal(done.workedDurationText, '9小时3分')
})

test('跨日夜班在下班前不提前弹窗，到次日下班点才触发提醒', () => {
  // 2026-12-11 23:30 上海时间 = UTC 15:30，22:00-06:00 班次还剩 6小时30分
  const nightWorking = workSchedule.evaluateWorkShift({
    checkedIn: true,
    checkedOut: false,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 22:00:00',
    workStartTime: '22:00',
    workEndTime: '06:00',
    workScheduleConfigured: true,
    now: new Date('2026-12-11T15:30:00Z'),
  })
  assert.equal(nightWorking.isCrossDay, true)
  assert.equal(nightWorking.phase, 'working')
  assert.equal(nightWorking.remainingMinutes, 390)

  // 2026-12-12 06:05 上海时间 = UTC 2026-12-11T22:05:00Z -> 到点
  const nightDue = workSchedule.evaluateWorkShift({
    checkedIn: true,
    checkedOut: false,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 22:00:00',
    workStartTime: '22:00',
    workEndTime: '06:00',
    workScheduleConfigured: true,
    now: new Date('2026-12-11T22:05:00Z'),
  })
  assert.equal(nightDue.phase, 'off_work_due')
  assert.equal(nightDue.overtimeMinutes, 5)
})

test('下班提醒触发器尊重提醒开关、30分钟暂缓、今日静音及已下班状态', () => {
  const dueNow = new Date('2026-12-11T10:05:00Z') // 上海 18:05
  const base = {
    isLoggedIn: true,
    checkedIn: true,
    checkedOut: false,
    checkInDate: '2026-12-11',
    checkInTime: '2026-12-11 09:00:00',
    workStartTime: '09:00',
    workEndTime: '18:00',
    workScheduleConfigured: true,
    reminderEnabled: true,
    now: dueNow,
  }
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt(base), true)
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt({ ...base, reminderEnabled: false }), false)
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt({ ...base, checkedOut: true }), false)
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt({ ...base, dismissedDate: '2026-12-11' }), false)
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt({ ...base, snoozeUntilMs: dueNow.getTime() + 60000 }), false)
  assert.equal(workSchedule.shouldTriggerOffWorkPrompt({ ...base, snoozeUntilMs: dueNow.getTime() - 1000 }), true)
})

test('亲切询问文案根据加班时长自然过渡，底部导航微标准确反映该下班与已下班', () => {
  const onTimeCopy = workSchedule.getOffWorkPromptCopy({ animalName: '卡皮巴拉', workEndTime: '18:00', overtimeMinutes: 2 })
  assert.match(onTimeCopy.title, /18:00/)
  assert.match(onTimeCopy.message, /卡皮巴拉/)

  const overtimeCopy = workSchedule.getOffWorkPromptCopy({ animalName: '羊驼', workEndTime: '18:00', overtimeMinutes: 75 })
  assert.match(overtimeCopy.title, /加班 1小时15分/)
  assert.match(overtimeCopy.message, /羊驼/)

  assert.equal(ranchTabbar.getGrasslandStatusPill({ isLoggedIn: true, checkedIn: true, offWorkDue: true }).label, '该下班')
  assert.equal(ranchTabbar.getGrasslandStatusPill({ isLoggedIn: true, checkedIn: true, checkedOut: true }).label, '已下班')
})
