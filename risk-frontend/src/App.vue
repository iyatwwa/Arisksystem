<template>
  <router-view />
</template>

<script setup>
// 这里不需要写任何逻辑
</script>

<style>
/* 清除浏览器默认边距，让我们的全屏页面铺满 */
html,
body,
#app {
  margin: 0;
  padding: 0;
  width: 100%;
  height: 100%;
  font-family:
    "Helvetica Neue", Helvetica, "PingFang SC", "Hiragino Sans GB",
    "Microsoft YaHei", "微软雅黑", Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
}
</style>
