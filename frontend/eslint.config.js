import js from '@eslint/js'
import vue from 'eslint-plugin-vue'
import globals from 'globals'
import prettier from 'eslint-config-prettier'

const DOM_TRUC_TIEP = 'Dùng template và ref của Vue, không đụng thẳng DOM.'

export default [
  js.configs.recommended,
  ...vue.configs['flat/recommended'],
  prettier,
  {
    languageOptions: { globals: globals.browser },
    rules: {
      'max-lines': ['error', { max: 250, skipBlankLines: true }],
      'vue/no-v-html': 'error',
      'vue/multi-word-component-names': 'off',
      'no-restricted-globals': ['error', { name: 'fetch', message: 'Gọi Java qua src/api.js.' }, { name: 'localStorage', message: 'Lưu qua kho cấu hình.' }],
      'no-restricted-properties': [
        'error',
        { object: 'document', property: 'querySelector', message: DOM_TRUC_TIEP },
        { object: 'document', property: 'querySelectorAll', message: DOM_TRUC_TIEP },
        { object: 'document', property: 'getElementById', message: DOM_TRUC_TIEP },
        { property: 'innerHTML', message: DOM_TRUC_TIEP },
        { property: 'insertAdjacentHTML', message: DOM_TRUC_TIEP },
      ],
    },
  },
  { files: ['gia-lap/**', '*.config.js'], languageOptions: { globals: globals.node } },
  { files: ['src/api.js'], rules: { 'no-restricted-globals': 'off' } },
]
