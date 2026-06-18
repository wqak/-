const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  publicPath: '/',
  lintOnSave: false,
  transpileDependencies: ['pinia'],

  // 🔥 核心1：开发环境也彻底关闭所有sourcemap（砍掉80%体积）
  configureWebpack: {
    devtool: false, // 彻底关闭调试文件，体积暴减
    optimization: {
      splitChunks: {
        chunks: 'all',
        maxSize: 100 * 1024, // 强制每个文件≤100KB（远低于natapp限制）
      }
    }
  },

  // 🔥 核心2：关闭开发环境热更新/多余代码，进一步瘦身
  chainWebpack: (config) => {
    config.plugins.delete('preload')
    config.plugins.delete('prefetch')
  },

  devServer: {
    port: 8081,
    host: '0.0.0.0',
    allowedHosts: 'all',
    historyApiFallback: true,

    // 你的代理保持不变
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        pathRewrite: { '^/api': '/api' }
      },
      '/uploads': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})