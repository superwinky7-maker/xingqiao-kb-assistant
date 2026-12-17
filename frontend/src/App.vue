<template>
  <el-container class="app-layout">
    <el-aside width="220px" class="app-aside">
      <div class="brand">星桥知识助手</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#1f2d3d"
        text-color="#c0c4cc"
        active-text-color="#409eff"
      >
        <el-menu-item index="/">工作台</el-menu-item>
        <el-menu-item index="/chat">智能问答</el-menu-item>
        <el-menu-item index="/guide">使用说明</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="app-header">
        <div class="header-title">星桥科技 · 制度问答助手</div>
        <div class="header-right">
          <el-tag type="warning" effect="plain">模拟演示资料</el-tag>
          <span class="user-label">当前身份：</span>
          <el-select
            :model-value="userStore.currentUserCode"
            style="width: 200px"
            @change="userStore.setUserCode"
          >
            <el-option
              v-for="u in userStore.users"
              :key="u.code"
              :label="u.name"
              :value="u.code"
            />
          </el-select>
        </div>
      </el-header>

      <el-main class="app-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { useUserStore } from './stores/user'

const userStore = useUserStore()
</script>