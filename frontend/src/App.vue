<template>
  <!-- 
    App.vue 是应用的根组件
    所有页面都会在这里渲染
    router-view 是路由出口，根据 URL 显示不同页面
  -->
  <router-view />
</template>

<script setup>
/**
 * script setup 是 Vue 3 的语法糖
 * 让代码更简洁，不需要手动导出组件
 */
</script>

<style>
/**
 * 全局样式
 * 这里定义的样式会影响整个应用
 */
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB',
    'Microsoft YaHei', '微软雅黑', Arial, sans-serif;
  background-color: #f5f7fa;
}
</style>
