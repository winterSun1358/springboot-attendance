<template>
  <!-- 根组件：路由入口，所有页面基于 router-view 渲染 -->
  <router-view />
</template>

<script setup>
// 根组件 — 仅提供路由出口，无需额外逻辑
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body, #app {
  width: 100%;
  height: 100%;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}
</style>