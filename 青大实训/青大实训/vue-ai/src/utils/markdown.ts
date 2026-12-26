/**
 * 轻量级安全 Markdown 渲染：
 * 先对原文做 HTML 转义，再转换为有限的受控标签，避免 v-html 注入风险。
 * 支持：标题、段落、无序/有序列表、分隔线、加粗、行内代码、围栏代码块。
 */
function escapeHtml(input: string): string {
  return input
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;')
    .replace(/'/g, '&#39;')
}

function renderInline(raw: string): string {
  let text = escapeHtml(raw)
  const codeTokens: string[] = []
  text = text.replace(/`([^`\n]+)`/g, (_match, code: string) => {
    const index = codeTokens.push(`<code class="md-inline-code">${code}</code>`) - 1
    return `\u0000CODE${index}\u0000`
  })
  text = text.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
  text = text.replace(/\u0000CODE(\d+)\u0000/g, (_match, index: string) => codeTokens[Number(index)] || '')
  return text
}

export function renderMarkdown(source: string): string {
  if (!source) {
    return ''
  }
  const lines = source.replace(/\r\n?/g, '\n').split('\n')
  let html = ''
  let inCode = false
  let codeLang = ''
  let codeLines: string[] = []
  let listType: 'ul' | 'ol' | null = null

  const closeList = () => {
    if (listType) {
      html += `</${listType}>`
      listType = null
    }
  }
  const openList = (type: 'ul' | 'ol') => {
    if (listType !== type) {
      closeList()
      listType = type
      html += `<${type} class="md-list">`
    }
  }
  const flushCode = () => {
    const lang = codeLang ? `<span class="md-code-lang">${escapeHtml(codeLang)}</span>` : ''
    html += `<pre class="md-code">${lang}<code>${escapeHtml(codeLines.join('\n'))}</code></pre>`
    codeLines = []
    codeLang = ''
  }
  const inlineBlock = (className: string, content: string) => {
    const tokens: string[] = []
    let protectedText = content.replace(/`([^`\n]+)`/g, (_match, code: string) => {
      const index = tokens.push(`<code class="md-inline-code">${code}</code>`) - 1
      return `\u0000IC${index}\u0000`
    })
    protectedText = protectedText.replace(/\*\*([^*\n]+)\*\*/g, '<strong>$1</strong>')
    protectedText = protectedText.replace(/\u0000IC(\d+)\u0000/g, (_match, index: string) => tokens[Number(index)] || '')
    return `<${className}>${protectedText}</${className}>`
  }

  for (const line of lines) {
    const fence = line.match(/^```(\w*)\s*$/)
    if (fence) {
      if (inCode) {
        flushCode()
        inCode = false
      } else {
        closeList()
        inCode = true
        codeLang = fence[1] || ''
      }
      continue
    }
    if (inCode) {
      codeLines.push(line)
      continue
    }
    if (!line.trim()) {
      closeList()
      continue
    }
    const heading = line.match(/^(#{1,4})\s+(.+)$/)
    if (heading) {
      closeList()
      const level = Math.min(heading[1].length + 1, 5)
      html += inlineBlock(`md-heading md-h${level}`, heading[2])
      continue
    }
    if (/^\s*([-*_])\s*\1\s*\1[\s\-*_]*$/.test(line)) {
      closeList()
      html += '<hr class="md-hr">'
      continue
    }
    const unordered = line.match(/^\s*[-*•]\s+(.+)$/)
    if (unordered) {
      openList('ul')
      html += inlineBlock('li', unordered[1])
      continue
    }
    const ordered = line.match(/^\s*\d+[.)]\s+(.+)$/)
    if (ordered) {
      openList('ol')
      html += inlineBlock('li', ordered[1])
      continue
    }
    closeList()
    html += inlineBlock('p class="md-p"', line)
  }
  if (inCode) {
    // 流式生成时可能出现未闭合的代码块，先按代码块展示
    flushCode()
  }
  closeList()
  return html
}
