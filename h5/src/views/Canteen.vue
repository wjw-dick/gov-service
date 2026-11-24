<template>
  <div class="page">
    <van-nav-bar title="餐饮预约" left-arrow @click-left="router.back()">
      <template #right><span class="muted" @click="router.push('/canteen/my')">我的预约</span></template>
    </van-nav-bar>
    <van-tabs v-model:active="dayIndex" @change="load">
      <van-tab v-for="(day, index) in days" :key="index" :title="day.label" />
    </van-tabs>
    <div class="card">
      <div v-for="schedule in schedules" :key="schedule.id" class="schedule">
        <div class="row-between">
          <div class="meal">{{ mealName(schedule.mealType) }} · {{ sceneName(schedule.scene) }}</div>
          <span class="status" :class="{ sold: schedule.remain === 0 }">余 {{ schedule.remain }} / {{ schedule.capacity }}</span>
        </div>
        <div class="muted">{{ schedule.canteenName }} · {{ schedule.scheduleDate }}</div>
        <div class="dishes">
          <span v-for="dish in schedule.dishes" :key="dish.id" class="dish">{{ dish.dishName }} ¥{{ dish.price }}</span>
        </div>
        <div class="row-between">
          <span class="muted">{{ schedule.remark }}</span>
          <van-button size="small" type="primary" :disabled="schedule.remain === 0" @click="openReserve(schedule)">预约</van-button>
        </div>
      </div>
      <div v-if="schedules.length === 0" class="empty">当日暂无可预约日程</div>
    </div>

    <van-popup v-model:show="reserveShow" position="bottom" round>
      <div class="reserve-panel">
        <div class="card-title">{{ current?.canteenName }} · {{ mealName(current?.mealType) }}</div>
        <van-radio-group v-model="dishId">
          <van-cell v-for="dish in current?.dishes || []" :key="dish.id" :title="`${dish.dishName} ¥${dish.price}`" clickable @click="dishId = dish.id">
            <template #right-icon><van-radio :name="dish.id" /></template>
          </van-cell>
        </van-radio-group>
        <div class="row-between qty">
          <span>预约数量</span>
          <van-stepper v-model="quantity" min="1" :max="current?.remain || 1" />
        </div>
        <van-button type="primary" block round class="submit" @click="reserve">提交预约</van-button>
      </div>
    </van-popup>
  </div>
</template>

<script setup lang="ts">
import { computed, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { showSuccessToast, showToast } from 'vant'
import { canteenApi } from '../apiModules'

const router = useRouter()
const dayIndex = ref(0)
const schedules = ref<any[]>([])
const reserveShow = ref(false)
const current = ref<any>(null)
const dishId = ref<number | null>(null)
const quantity = ref(1)

const days = computed(() => {
  const list = []
  for (let i = 0; i < 4; i++) {
    const date = new Date()
    date.setDate(date.getDate() + i)
    const value = date.toISOString().slice(0, 10)
    list.push({ label: i === 0 ? '今天' : i === 1 ? '明天' : value.slice(5), value })
  }
  return list
})

const mealMap: Record<string, string> = { BREAKFAST: '早餐', LUNCH: '午餐', DINNER: '晚餐' }
const sceneMap: Record<string, string> = {
  WORKDAY_BOX: '工作日盒饭', LIGHT_FOOD: '轻食', BAKERY: '面包房', OFFICIAL: '公务用餐', WEEKEND_DINNER: '周末晚餐'
}
const mealName = (v: string) => mealMap[v] || v || ''
const sceneName = (v: string) => sceneMap[v] || v || ''

async function load() {
  const res: any = await canteenApi.schedules({ date: days.value[dayIndex.value].value })
  schedules.value = res.data || []
}

function openReserve(schedule: any) {
  current.value = schedule
  dishId.value = schedule.dishes?.[0]?.id || null
  quantity.value = 1
  reserveShow.value = true
}

async function reserve() {
  if (!dishId.value) {
    showToast('请选择餐品')
    return
  }
  await canteenApi.reserve({ scheduleId: current.value.id, dishId: dishId.value, quantity: quantity.value })
  showSuccessToast('预约成功')
  reserveShow.value = false
  load()
}

onMounted(load)
</script>

<style scoped>
.schedule { padding: 14px 0; border-bottom: 1px solid #f1f5f9; }
.schedule:last-child { border-bottom: none; }
.meal { font-size: 15px; font-weight: 600; }
.status { font-size: 11px; color: #16a34a; }
.status.sold { color: #dc2626; }
.dishes { display: flex; flex-wrap: wrap; gap: 6px; margin: 10px 0; }
.dish { font-size: 11px; background: #f3f6fb; border-radius: 10px; padding: 4px 8px; color: #4b5563; }
.reserve-panel { padding: 18px 16px 24px; }
.qty { padding: 14px 0; }
.submit { margin-top: 8px; }
</style>
