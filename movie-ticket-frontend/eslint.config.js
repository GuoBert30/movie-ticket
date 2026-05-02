import js from '@eslint/js'
import pluginVue from 'eslint-plugin-vue'
import * as parserVue from 'vue-eslint-parser'
import configPrettier from 'eslint-config-prettier/recommended'
import pluginPrettier from 'eslint-plugin-prettier/recommended'

export default [
  {
    name: 'app/files-to-lint',
    files: ['**/*.{ts,mts,tsx,vue}'],
  },
  {
    name: 'app/files-to-ignore',
    ignores: ['**/dist/**', '**/dist-ssr/**', '**/coverage/**'],
  },
  js.configs.recommended,
  ...pluginVue.configs['flat/essential'],
  configPrettier,
  pluginPrettier,
  {
    files: ['**/*.vue'],
    languageOptions: { parser: parserVue, parserOptions: { ecmaVersion: 'latest', sourceType: 'module' } },
    rules: {
      'vue/multi-word-component-names': 'off',
      'prettier/prettier': 'warn'
    }
  },
  {
    files: ['**/*.{ts,mts,tsx}'],
    rules: {
      'prettier/prettier': 'warn'
    }
  }
]