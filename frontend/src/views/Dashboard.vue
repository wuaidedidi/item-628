<template>
  <div class="dashboard">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <div class="stat-card blue">
          <el-icon class="stat-icon"><House /></el-icon>
          <div class="stat-value">{{ stats.warehouseCount || 0 }}</div>
          <div class="stat-label">仓库数量</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card green">
          <el-icon class="stat-icon"><Goods /></el-icon>
          <div class="stat-value">{{ stats.productCount || 0 }}</div>
          <div class="stat-label">商品种类</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card orange">
          <el-icon class="stat-icon"><Box /></el-icon>
          <div class="stat-value">{{ stats.totalStock || 0 }}</div>
          <div class="stat-label">库存总量</div>
        </div>
      </el-col>
      <el-col :span="6">
        <div class="stat-card purple">
          <el-icon class="stat-icon"><Warning /></el-icon>
          <div class="stat-value">{{ stats.lowStockCount || 0 }}</div>
          <div class="stat-label">库存预警</div>
        </div>
      </el-col>
    </el-row>
    
    <!-- 今日统计 -->
    <el-row :gutter="20" class="today-stat-row">
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="today-stat">
            <div class="today-stat-icon download">
              <el-icon><Download /></el-icon>
            </div>
            <div class="today-stat-info">
              <div class="value">{{ stats.todayStockInCount || 0 }}</div>
              <div class="label">今日入库单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="today-stat">
            <div class="today-stat-icon upload">
              <el-icon><Upload /></el-icon>
            </div>
            <div class="today-stat-info">
              <div class="value">{{ stats.todayStockOutCount || 0 }}</div>
              <div class="label">今日出库单</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="today-stat">
            <div class="today-stat-icon pending">
              <el-icon><Clock /></el-icon>
            </div>
            <div class="today-stat-info">
              <div class="value">{{ stats.pendingStockInCount || 0 }}</div>
              <div class="label">待审核入库</div>
            </div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover">
          <div class="today-stat">
            <div class="today-stat-icon pending-out">
              <el-icon><Timer /></el-icon>
            </div>
            <div class="today-stat-info">
              <div class="value">{{ stats.pendingStockOutCount || 0 }}</div>
              <div class="label">待审核出库</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 图表 -->
    <el-row :gutter="20" class="chart-row">
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">出入库趋势 (近7天)</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart class="chart" :option="trendChartOption" autoresize />
          </div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span class="title">仓库库存分布</span>
            </div>
          </template>
          <div class="chart-container">
            <v-chart class="chart" :option="warehouseChartOption" autoresize />
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 库存预警 -->
    <el-card shadow="hover" class="alert-card">
      <template #header>
        <div class="card-header">
          <span class="title">
            <el-icon color="#e6a23c"><Warning /></el-icon>
            库存预警
          </span>
          <el-button type="primary" link @click="$router.push('/inventory')">
            查看更多
          </el-button>
        </div>
      </template>
      <el-table :data="lowStockList" style="width: 100%" max-height="300">
        <el-table-column prop="productName" label="商品名称" min-width="150" />
        <el-table-column prop="productCode" label="商品编码" width="120" />
        <el-table-column prop="warehouseName" label="所在仓库" width="150" />
        <el-table-column prop="quantity" label="当前库存" width="100" align="center">
          <template #default="{ row }">
            <el-tag type="danger">{{ row.quantity }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="warningStock" label="预警值" width="100" align="center" />
      </el-table>
    </el-card>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent, TitleComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { House, Goods, Box, Warning, Download, Upload, Clock, Timer } from '@element-plus/icons-vue'
import api from '@/api'

use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent, TitleComponent])

const stats = ref({})
const lowStockList = ref([])
const trendData = ref({ dates: [], stockInCounts: [], stockOutCounts: [] })
const warehouseDistribution = ref([])

const trendChartOption = computed(() => ({
  tooltip: {
    trigger: 'axis'
  },
  legend: {
    data: ['入库', '出库']
  },
  grid: {
    left: '3%',
    right: '4%',
    bottom: '3%',
    containLabel: true
  },
  xAxis: {
    type: 'category',
    data: trendData.value.dates
  },
  yAxis: {
    type: 'value'
  },
  series: [
    {
      name: '入库',
      type: 'line',
      smooth: true,
      data: trendData.value.stockInCounts,
      itemStyle: { color: '#67c23a' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(103, 194, 58, 0.3)' },
            { offset: 1, color: 'rgba(103, 194, 58, 0)' }
          ]
        }
      }
    },
    {
      name: '出库',
      type: 'line',
      smooth: true,
      data: trendData.value.stockOutCounts,
      itemStyle: { color: '#409eff' },
      areaStyle: {
        color: {
          type: 'linear',
          x: 0, y: 0, x2: 0, y2: 1,
          colorStops: [
            { offset: 0, color: 'rgba(64, 158, 255, 0.3)' },
            { offset: 1, color: 'rgba(64, 158, 255, 0)' }
          ]
        }
      }
    }
  ]
}))

const warehouseChartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    formatter: '{b}: {c} ({d}%)'
  },
  series: [
    {
      type: 'pie',
      radius: ['35%', '60%'],
      center: ['50%', '55%'],
      avoidLabelOverlap: true,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#fff',
        borderWidth: 2
      },
      label: {
        show: true,
        position: 'outside',
        formatter: '{b}\n{d}%',
        fontSize: 12
      },
      labelLine: {
        show: true,
        length: 10,
        length2: 15
      },
      data: warehouseDistribution.value.map((item, index) => ({
        name: item.warehouseName,
        value: item.quantity,
        itemStyle: {
          color: ['#4facfe', '#43e97b', '#fa709a', '#a18cd1', '#fbc2eb'][index % 5]
        }
      }))
    }
  ]
}))

const fetchData = async () => {
  try {
    const [dashboardRes, lowStockRes, trendRes, warehouseRes] = await Promise.all([
      api.report.getDashboard(),
      api.report.getLowStock(),
      api.report.getStockTrend(),
      api.report.getWarehouseDistribution()
    ])
    
    if (dashboardRes.code === 200) {
      stats.value = dashboardRes.data
    }
    if (lowStockRes.code === 200) {
      lowStockList.value = lowStockRes.data.slice(0, 5)
    }
    if (trendRes.code === 200) {
      trendData.value = trendRes.data
    }
    if (warehouseRes.code === 200) {
      warehouseDistribution.value = warehouseRes.data
    }
  } catch (error) {
    console.error('获取仪表盘数据失败:', error)
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style lang="scss" scoped>
.dashboard {
  .stat-row {
    margin-bottom: 20px;
  }
  
  .today-stat-row {
    margin-bottom: 20px;
    
    .el-card {
      :deep(.el-card__body) {
        padding: 20px;
      }
    }
    
    .today-stat {
      display: flex;
      align-items: center;
      gap: 16px;
      
      .today-stat-icon {
        width: 48px;
        height: 48px;
        border-radius: 12px;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 24px;
        
        &.download {
          background: rgba(103, 194, 58, 0.1);
          color: #67c23a;
        }
        
        &.upload {
          background: rgba(64, 158, 255, 0.1);
          color: #409eff;
        }
        
        &.pending {
          background: rgba(230, 162, 60, 0.1);
          color: #e6a23c;
        }
        
        &.pending-out {
          background: rgba(245, 108, 108, 0.1);
          color: #f56c6c;
        }
      }
      
      .today-stat-info {
        .value {
          font-size: 24px;
          font-weight: 700;
          color: #303133;
        }
        
        .label {
          font-size: 13px;
          color: #909399;
        }
      }
    }
  }
  
  .chart-row {
    margin-bottom: 20px;
    
    .chart-container {
      height: 300px;
      
      .chart {
        width: 100%;
        height: 100%;
      }
    }
  }
  
  .alert-card {
    .card-header {
      display: flex;
      align-items: center;
      justify-content: space-between;
      
      .title {
        display: flex;
        align-items: center;
        gap: 8px;
        font-size: 16px;
        font-weight: 600;
      }
    }
  }
}
</style>
