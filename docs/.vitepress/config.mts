import { defineConfig } from 'vitepress'

export default defineConfig({
  lang: 'zh-CN',
  title: 'CanaryChrono',
  description: '测量你真正投入时间的 Android 任务清单',
  cleanUrls: true,
  themeConfig: {
    logo: '/logo.svg',
    nav: [
      { text: '首页', link: '/' },
      { text: '使用指南', link: '/guide/quick-start' },
      { text: '项目源码', link: 'https://github.com/BOOMDEE/CanaryChrono' }
    ],
    sidebar: {
      '/guide/': [
        { text: '开始使用', items: [
          { text: '快速开始', link: '/guide/quick-start' },
          { text: '任务与计时', link: '/guide/tasks' },
          { text: '提醒、重复与列表', link: '/guide/organization' },
          { text: '语言与主题', link: '/guide/settings' }
        ] },
        { text: '开发者', items: [
          { text: '架构与数据', link: '/guide/architecture' },
          { text: '构建与测试', link: '/guide/development' }
        ] }
      ]
    },
    search: { provider: 'local' },
    socialLinks: [{ icon: 'github', link: 'https://github.com/BOOMDEE/CanaryChrono' }],
    footer: { message: 'Apache License 2.0', copyright: 'CanaryChrono 开源项目' },
    editLink: { pattern: 'https://github.com/BOOMDEE/CanaryChrono/edit/main/docs/:path' }
  }
})
