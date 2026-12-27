import { mergeConfig } from 'vite'
import baseConfig from './vite.config'

export default mergeConfig(baseConfig, {
  server: {
    proxy: {
      '/api/v1': 'http://127.0.0.1:18080',
    },
  },
})