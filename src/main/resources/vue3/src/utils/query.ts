/**
 * 查询参数类型：只允许能安全序列化的基础类型。
 */
export type QueryValue = string | number | boolean | null | undefined

export type QueryParams = Record<string, QueryValue>

/**
 * 拼接带查询参数的 URL，所有参数值统一做百分号编码。
 *
 * 为什么不能直接用模板字符串拼：
 * 在 URL 查询串里，`+` 属于 application/x-www-form-urlencoded 语义，
 * 表示“空格”。Tomcat / Servlet 用 URLDecoder 解析查询串时会把 `+` 还原成空格，
 * 所以 `?account=a+b` 到达后端时 account 变成 `a b`，与库里数据对不上。
 * 除此之外，未编码的 `#` 会把后面的参数全部截断，`&`、`=` 会把一个参数拆成多个，
 * `%` 可能导致 Tomcat 直接返回 400。
 *
 * URLSearchParams 会把特殊字符转义成安全形式：
 * `+` -> `%2B`、`#` -> `%23`、`&` -> `%26`、`=` -> `%3D`、`%` -> `%25`，
 * 后端解码后即可得到原始值。
 */
export function buildQueryUrl(path: string, params: QueryParams = {}): string {
  const search = new URLSearchParams()

  Object.keys(params).forEach((key) => {
    const value = params[key]
    // null / undefined 不下发；空串同样视为“未填写”，与后端 StringUtils.hasText 的语义保持一致
    if (value === null || value === undefined || value === '') {
      return
    }
    search.append(key, String(value))
  })

  const query = search.toString()
  if (!query) {
    return path
  }
  return path.includes('?') ? `${path}&${query}` : `${path}?${query}`
}
