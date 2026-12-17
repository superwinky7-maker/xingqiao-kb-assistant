<template>
  <div class="home-page">
    <el-card shadow="never" class="hero-card">
      <div class="hero-left">
        <h2>星桥科技企业智能知识库与 AI 助手</h2>
        <p>
          面向企业内部员工的制度查询与业务服务助手，覆盖人力资源、财务报销、行政办公、IT
          服务和新员工入职五类模拟制度资料。
        </p>
        <div class="hero-tags">
          <el-tag type="warning" effect="plain">模拟企业演示资料</el-tag>
          <el-tag type="info" effect="plain">基于 RAG 知识检索</el-tag>
          <el-tag type="success" effect="plain">答案附带引用来源</el-tag>
        </div>
        <el-button type="primary" size="large" @click="$router.push('/chat')">
          进入智能问答
        </el-button>
      </div>
    </el-card>

    <h3 class="section-title">业务场景入口</h3>
    <div class="scene-grid">
      <el-card
        v-for="item in scenes"
        :key="item.title"
        shadow="hover"
        class="scene-card"
        @click="goChat(item.example)"
      >
        <div class="scene-title">{{ item.title }}</div>
        <div class="scene-desc">{{ item.desc }}</div>
        <div class="scene-example">示例：{{ item.example }}</div>
      </el-card>
    </div>

    <h3 class="section-title">常见问题快捷入口</h3>
    <el-card shadow="never">
      <div class="quick-grid">
        <el-button
          v-for="q in quickQuestions"
          :key="q"
          plain
          class="quick-btn"
          @click="goChat(q)"
        >
          {{ q }}
        </el-button>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'

const router = useRouter()

const scenes = [
  {
    title: '人力资源',
    desc: '考勤补卡、请假审批、试用期与转正、员工基础制度',
    example: '连续2个工作日病假需要补充什么材料？'
  },
  {
    title: '财务报销',
    desc: '住宿标准、差旅餐费、办公用品、客户招待与报销进度',
    example: '普通员工住宿标准每晚多少？超过350元怎么办？'
  },
  {
    title: '行政办公',
    desc: '访客登记、会议室预约、办公用品申领与设施报修',
    example: '会议室预约开始后15分钟未使用会怎样？'
  },
  {
    title: 'IT 服务',
    desc: '账号安全、设备申领、工单优先级、钓鱼邮件处理',
    example: 'IT服务P1紧急的响应目标是什么？'
  },
  {
    title: '新员工入职',
    desc: '入职当天流程、账号权限、设备领取与导师安排',
    example: '新员工缺少项目系统权限应该怎么办？'
  }
]

const quickQuestions = [
  '忘记打卡后应在几个工作日内提交补卡申请？',
  '普通员工住宿标准每晚多少？超过350元怎么办？',
  '连续3个工作日事假需要谁审批？',
  '客户招待必须事前申请吗？需要说明哪些内容？',
  'IT服务P1紧急的响应目标是什么？响应目标等于解决时限吗？',
  '新员工入职当天办理流程是怎样的？'
]

function goChat(question) {
  router.push({
    path: '/chat',
    query: { q: question }
  })
}
</script>

<style scoped>
.home-page {
  max-width: 1100px;
  margin: 0 auto;
}

.hero-card {
  margin-bottom: 20px;
}

.hero-left h2 {
  margin: 0 0 10px;
  color: #303133;
}

.hero-left p {
  color: #606266;
  line-height: 1.7;
  margin: 0 0 12px;
}

.hero-tags {
  display: flex;
  gap: 8px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.section-title {
  margin: 18px 0 12px;
  font-size: 16px;
  color: #303133;
}

.scene-grid {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
  gap: 14px;
}

.scene-card {
  cursor: pointer;
}

.scene-title {
  font-size: 15px;
  font-weight: 600;
  color: #303133;
  margin-bottom: 6px;
}

.scene-desc {
  font-size: 13px;
  color: #606266;
  line-height: 1.5;
  margin-bottom: 8px;
}

.scene-example {
  font-size: 12px;
  color: #909399;
}

.quick-grid {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.quick-btn {
  margin: 0;
}
</style>