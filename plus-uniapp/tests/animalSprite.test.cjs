// 验证历史素材快照在真机地址下可加载，且不会修改外部素材或签名参数。
const assert = require('node:assert/strict')
const { readFileSync } = require('node:fs')
const path = require('node:path')
const { test } = require('node:test')
const vm = require('node:vm')
const ts = require('typescript')

const source = readFileSync(path.join(__dirname, '../src/utils/animalSprite.ts'), 'utf8')
const compiled = ts.transpileModule(source, {
  compilerOptions: { module: ts.ModuleKind.CommonJS, target: ts.ScriptTarget.ES2015 },
}).outputText
const context = { exports: {} }
vm.runInNewContext(compiled, context)
const { resolveAnimalSpriteUrl } = context.exports
const base = 'http://192.168.124.53:5501'
const resource = '/resources/ryplus_uni/000000/2026/10/29/animal.png'

test('历史回环素材使用手机可访问的当前后端和端口', () => {
  for (const host of ['127.0.0.1:5500', '127.0.0.2:5500', 'localhost:5500', '0.0.0.0:5500', '[::1]:5500']) {
    assert.equal(resolveAnimalSpriteUrl(`http://${host}${resource}`, base), base + resource)
  }
})

test('支持 HTTPS 与省略协议的历史本地素材', () => {
  assert.equal(resolveAnimalSpriteUrl(`https://localhost${resource}`, base), base + resource)
  assert.equal(resolveAnimalSpriteUrl(`//127.0.0.1:5500${resource}`, base), base + resource)
})

test('相对上传路径和后端代理前缀保持正确', () => {
  for (const source of [resource, resource.slice(1)]) {
    assert.equal(resolveAnimalSpriteUrl(source, 'https://api.example.com/prod-api/'), `https://api.example.com/prod-api${resource}`)
  }
})

test('素材路径编码、查询参数和片段保持原样', () => {
  const suffix = `${resource}?name=%E5%8A%A8%E7%89%A9&signature=a%2Fb%2Bc#frame`
  assert.equal(resolveAnimalSpriteUrl(`http://127.0.0.1:5500${suffix}`, base), base + suffix)
})

test('外部素材、近似域名、非上传路径和打包资源不被重写', () => {
  for (const source of [
    `https://cdn.example.com${resource}?signature=abc`,
    `//cdn.example.com${resource}`,
    `https://localhost.example.com${resource}`,
    `https://127.0.0.1.example.com${resource}`,
    'http://localhost:5500/other/animal.png',
    '/static/images/animal.png',
    'wxfile://tmp/animal.png',
    'data:image/png;base64,abc',
  ]) {
    assert.equal(resolveAnimalSpriteUrl(source, base), source)
  }
})

test('空地址不拼接，重复解析稳定', () => {
  assert.equal(resolveAnimalSpriteUrl('  ', base), '')
  assert.equal(resolveAnimalSpriteUrl(`http://localhost${resource}`, ''), `http://localhost${resource}`)
  const resolved = resolveAnimalSpriteUrl(`http://localhost${resource}`, base)
  assert.equal(resolveAnimalSpriteUrl(resolved, base), resolved)
})
