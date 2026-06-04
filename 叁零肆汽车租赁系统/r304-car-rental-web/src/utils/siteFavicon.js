import { resolveMediaUrl } from './mediaUrl.js'

/** 更新浏览器标签页左侧 favicon */
export function applySiteFavicon(url) {
  const href = resolveMediaUrl(url)
  let link = document.querySelector('link[rel="icon"]')
  if (!link) {
    link = document.createElement('link')
    link.rel = 'icon'
    document.head.appendChild(link)
  }
  if (href) {
    link.href = href
    return
  }
  link.href = 'data:,'
}
