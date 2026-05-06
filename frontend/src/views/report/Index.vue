<template>
  <div class="report-page">
    <div class="page-title">统计报表</div>
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover"><template #header><span class="title">出入库趋势 (近7天)</span></template><div class="chart-container"><v-chart class="chart" :option="trendOption" autoresize /></div></el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover"><template #header><span class="title">仓库库存分布</span></template><div class="chart-container"><v-chart class="chart" :option="warehouseOption" autoresize /></div></el-card>
      </el-col>
    </el-row>
    <el-card shadow="hover" style="margin-top: 20px">
      <template #header><span class="title">库存预警列表</span></template>
      <el-table :data="lowStockList" style="width: 100%">
        <el-table-column prop="productName" label="商品" min-width="150" />
        <el-table-column prop="productCode" label="编码" width="120" />
        <el-table-column prop="warehouseName" label="仓库" width="150" />
        <el-table-column prop="quantity" label="当前库存" width="100" align="center"><template #default="{ row }"><el-tag type="danger">{{ row.quantity }}</el-tag></template></el-table-column>
        <el-table-column prop="warningStock" label="预警值" width="100" align="center" />
      </el-table>
    </el-card>
  </div>
</template>
<script setup>
import { ref, computed, onMounted } from 'vue'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { LineChart, PieChart } from 'echarts/charts'
import { GridComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import api from '@/api'
use([CanvasRenderer, LineChart, PieChart, GridComponent, TooltipComponent, LegendComponent])
const trendData = ref({ dates: [], stockInCounts: [], stockOutCounts: [] })
const warehouseData = ref([])
const lowStockList = ref([])
const trendOption = computed(() => ({ tooltip: { trigger: 'axis' }, legend: { data: ['入库', '出库'] }, grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true }, xAxis: { type: 'category', data: trendData.value.dates }, yAxis: { type: 'value' }, series: [{ name: '入库', type: 'line', smooth: true, data: trendData.value.stockInCounts, itemStyle: { color: '#67c23a' } }, { name: '出库', type: 'line', smooth: true, data: trendData.value.stockOutCounts, itemStyle: { color: '#409eff' } }] }))
const warehouseOption = computed(() => ({ tooltip: { trigger: 'item' }, series: [{ type: 'pie', radius: ['40%', '70%'], data: warehouseData.value.map((item, i) => ({ name: item.warehouseName, value: item.quantity, itemStyle: { color: ['#4facfe', '#43e97b', '#fa709a', '#a18cd1'][i % 4] } })) }] }))
const fetchData = async () => { const [t, w, l] = await Promise.all([api.report.getStockTrend(), api.report.getWarehouseDistribution(), api.report.getLowStock()]); if (t.code === 200) trendData.value = t.data; if (w.code === 200) warehouseData.value = w.data; if (l.code === 200) lowStockList.value = l.data }
onMounted(() => { fetchData() })
</script>
<style lang="scss" scoped>.report-page { .chart-container { height: 300px; .chart { width: 100%; height: 100%; } } }</style>
