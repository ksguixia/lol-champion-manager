<template>
  <div v-loading="loading">
    <div class="page-head">
      <div>
        <h1>数据看板</h1>
        <p>基于真实 MySQL 聚合查询返回的数据，使用 ECharts 展示英雄分布与攻略审核状态。</p>
      </div>
      <span class="count">平均难度 {{ Number(stats.avgDifficulty || 0).toFixed(1) }} / 10</span>
    </div>

    <div class="stats" style="margin-top: 22px">
      <div class="stat">
        <div class="num">{{ stats.totalChampions ?? 0 }}</div>
        <div class="label">英雄总数</div>
      </div>
      <div class="stat">
        <div class="num">{{ stats.approvedGuides ?? 0 }}</div>
        <div class="label">已发布攻略</div>
      </div>
      <div class="stat">
        <div class="num">{{ stats.pendingGuides ?? 0 }}</div>
        <div class="label">待审核攻略</div>
      </div>
      <div class="stat">
        <div class="num">{{ stats.totalUsers ?? 0 }}</div>
        <div class="label">注册用户</div>
      </div>
    </div>

    <div class="dashboard-grid">
      <div class="chart-panel">
        <h3>地区英雄分布</h3>
        <div class="chart-sub">每个地区收录的英雄数量</div>
        <div ref="forceChart" class="chart"></div>
      </div>
      <div class="chart-panel">
        <h3>英雄定位占比</h3>
        <div class="chart-sub">战士、法师、刺客、坦克、射手、辅助</div>
        <div ref="roleChart" class="chart"></div>
      </div>
      <div class="chart-panel">
        <h3>推荐分路分布</h3>
        <div class="chart-sub">按上单、打野、中单、下路、辅助统计</div>
        <div ref="laneChart" class="chart"></div>
      </div>
      <div class="chart-panel">
        <h3>攻略审核状态</h3>
        <div class="chart-sub">草稿 → 待审核 → 已发布 / 已驳回</div>
        <div ref="guideChart" class="chart"></div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onBeforeUnmount, onMounted, ref } from 'vue'
import * as echarts from 'echarts'
import { ElMessage } from 'element-plus'
import { statsApi } from '../api'
import { apiMessage } from '../api/http'

const loading = ref(true)
const stats = ref({})
const forceChart = ref()
const roleChart = ref()
const laneChart = ref()
const guideChart = ref()
const charts = []

const GOLD = '#c8aa6e'
const GOLD_LIGHT = '#f0e6d2'
const TEXT = '#c9d6e5'
const DIM = '#7d8899'

const statusNames = {
  DRAFT: '草稿',
  PENDING: '待审核',
  APPROVED: '已发布',
  REJECTED: '已驳回'
}

const statusColors = {
  DRAFT: '#7d8899',
  PENDING: '#f2b84b',
  APPROVED: '#2fbf71',
  REJECTED: '#c8323a'
}

onMounted(async () => {
  window.addEventListener('resize', resizeCharts)
  try {
    const { data } = await statsApi.overview()
    stats.value = data || {}
    await nextTick()
    renderCharts()
  } catch (error) {
    ElMessage.error(apiMessage(error, '统计数据加载失败'))
  } finally {
    loading.value = false
  }
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', resizeCharts)
  charts.forEach((chart) => chart.dispose())
})

function initChart(element) {
  const chart = echarts.init(element)
  charts.push(chart)
  return chart
}

function baseOption() {
  return {
    backgroundColor: 'transparent',
    textStyle: { fontFamily: 'Microsoft YaHei, PingFang SC, Arial', color: TEXT },
    tooltip: {
      backgroundColor: 'rgba(6,14,26,.96)',
      borderColor: 'rgba(200,170,110,.5)',
      textStyle: { color: GOLD_LIGHT }
    }
  }
}

function renderCharts() {
  renderForceChart()
  renderRoleChart()
  renderLaneChart()
  renderGuideChart()
}

function renderForceChart() {
  const data = stats.value.heroesByForce || []
  const chart = initChart(forceChart.value)
  chart.setOption({
    ...baseOption(),
    grid: { left: 36, right: 16, top: 32, bottom: 42 },
    xAxis: {
      type: 'category',
      data: data.map((item) => item.name),
      axisLine: { lineStyle: { color: 'rgba(200,170,110,.3)' } },
      axisLabel: { color: TEXT, interval: 0, fontSize: 11 },
      axisTick: { show: false }
    },
    yAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: 'rgba(200,170,110,.1)' } },
      axisLabel: { color: DIM }
    },
    series: [
      {
        type: 'bar',
        barWidth: '36%',
        data: data.map((item) => item.count),
        label: { show: true, position: 'top', color: GOLD_LIGHT },
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: GOLD_LIGHT },
            { offset: 0.35, color: GOLD },
            { offset: 1, color: 'rgba(168,134,63,.35)' }
          ]),
          borderColor: GOLD,
          borderWidth: 1
        }
      }
    ]
  })
}

function renderRoleChart() {
  const data = (stats.value.heroesByRole || []).map((item) => ({
    name: item.name,
    value: item.count
  }))
  const chart = initChart(roleChart.value)
  chart.setOption({
    ...baseOption(),
    tooltip: { ...baseOption().tooltip, trigger: 'item', formatter: '{b}：{c} 位（{d}%）' },
    legend: {
      orient: 'vertical',
      right: 16,
      top: 'center',
      textStyle: { color: TEXT },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [
      {
        type: 'pie',
        radius: ['38%', '68%'],
        center: ['38%', '52%'],
        roseType: 'radius',
        itemStyle: {
          borderColor: '#0a1428',
          borderWidth: 2
        },
        label: { show: false },
        data,
        color: ['#c8aa6e', '#0ac8b9', '#c8323a', '#5b8def', '#9b6bff', '#2fbf71']
      }
    ]
  })
}

function renderLaneChart() {
  const data = stats.value.heroesByLane || []
  const chart = initChart(laneChart.value)
  chart.setOption({
    ...baseOption(),
    grid: { left: 68, right: 40, top: 20, bottom: 26 },
    xAxis: {
      type: 'value',
      minInterval: 1,
      splitLine: { lineStyle: { color: 'rgba(200,170,110,.1)' } },
      axisLabel: { color: DIM }
    },
    yAxis: {
      type: 'category',
      data: data.map((item) => item.name),
      axisLine: { lineStyle: { color: 'rgba(200,170,110,.3)' } },
      axisLabel: { color: TEXT },
      axisTick: { show: false }
    },
    series: [
      {
        type: 'bar',
        barWidth: '42%',
        data: data.map((item) => item.count),
        label: { show: true, position: 'right', color: GOLD_LIGHT },
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
            { offset: 0, color: 'rgba(10,200,185,.55)' },
            { offset: 1, color: GOLD }
          ]),
          borderColor: GOLD,
          borderWidth: 1
        }
      }
    ]
  })
}

function renderGuideChart() {
  const data = (stats.value.guideStatus || []).map((item) => ({
    name: statusNames[item.name] || item.name,
    value: item.count,
    itemStyle: { color: statusColors[item.name] || GOLD }
  }))
  const chart = initChart(guideChart.value)
  chart.setOption({
    ...baseOption(),
    tooltip: { ...baseOption().tooltip, trigger: 'item', formatter: '{b}：{c} 篇（{d}%）' },
    legend: {
      orient: 'vertical',
      right: 16,
      top: 'center',
      textStyle: { color: TEXT },
      itemWidth: 10,
      itemHeight: 10
    },
    series: [
      {
        type: 'pie',
        radius: ['42%', '70%'],
        center: ['38%', '52%'],
        itemStyle: {
          borderColor: '#0a1428',
          borderWidth: 2
        },
        label: { show: false },
        data
      }
    ]
  })
}

function resizeCharts() {
  charts.forEach((chart) => chart.resize())
}
</script>
