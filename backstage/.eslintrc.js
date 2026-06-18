module.exports = {
  root: true,
  env: {
    node: true,
    es2021: true
  },
  extends: [
    'plugin:vue/essential',
    'eslint:recommended'
  ],
  parserOptions: {
    parser: 'babel-eslint',
    ecmaVersion: 2021
  },
  rules: {
    'no-console': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'no-debugger': process.env.NODE_ENV === 'production' ? 'warn' : 'off',
    'no-unused-vars': ['warn', { argsIgnorePattern: '^_' }],
    'vue/no-unused-components': 'warn',
    'vue/order-in-components': 'warn',
    'vue/attributes-order': 'warn',
    'vue/no-multi-spaces': 'warn',
    'vue/no-v-html': 'off',
    'eqeqeq': ['warn', 'always'],
    'no-var': 'warn',
    'prefer-const': 'warn'
  }
}
