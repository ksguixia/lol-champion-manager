export const DDRAGON_VERSION = '16.18.1'
export const DDRAGON = 'https://ddragon.leagueoflegends.com'

export function splashUrl(cid) {
  return `${DDRAGON}/cdn/img/champion/splash/${cid}_0.jpg`
}

export function loadingUrl(cid) {
  return `${DDRAGON}/cdn/img/champion/loading/${cid}_0.jpg`
}

export function iconUrl(cid) {
  return `${DDRAGON}/cdn/${DDRAGON_VERSION}/img/champion/${cid}.png`
}

export function spellUrl(file) {
  return `${DDRAGON}/cdn/${DDRAGON_VERSION}/img/spell/${file}.png`
}

export function imageChain(cid, type = 'splash') {
  if (!cid) {
    return []
  }
  const splash = splashUrl(cid)
  const loading = loadingUrl(cid)
  const icon = iconUrl(cid)
  if (type === 'icon') {
    return [icon, loading, splash]
  }
  if (type === 'loading') {
    return [loading, splash, icon]
  }
  return [splash, loading, icon]
}

export function statusLabel(status) {
  return {
    DRAFT: '草稿',
    PENDING: '待审核',
    APPROVED: '已发布',
    REJECTED: '已驳回'
  }[status] || status
}

export function formatDateTime(value) {
  if (!value) {
    return '—'
  }
  return String(value).replace('T', ' ').slice(0, 16)
}
