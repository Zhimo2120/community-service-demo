<template>
  <view class="page">
    <view
      class="activity-card"
      v-for="item in activityList"
      :key="item.activityId"
      @click="goDetail(item.activityId)"
    >
      <view class="card-header">
        <view class="activity-title">{{ item.title }}</view>
        <view class="status-tag" :class="getActivityStatusClass(item)">
          {{ getActivityStatusText(item) }}
        </view>
      </view>

      <view class="activity-content">
        {{ formatContent(item.content) }}
      </view>

      <view class="activity-info">
        <view class="info-row">
          <text class="label">活动时间：</text>
          <text>{{ formatTime(item.activityTime) }}</text>
        </view>

        <view class="info-row">
          <text class="label">报名截止：</text>
          <text>{{ formatTime(item.deadline) }}</text>
        </view>

        <view class="info-row">
          <text class="label">报名人数：</text>
          <text>{{ item.currentCount || 0 }} / {{ item.limitCount || 0 }} 人</text>
        </view>
      </view>
    </view>

    <view v-if="activityList.length === 0" class="empty">
      暂无活动
    </view>
  </view>
</template>

<script>
import { listActivity } from '@/api/activity'

export default {
  data() {
    return {
      activityList: []
    }
  },

  onLoad() {
    this.getActivityList()
  },

  onShow() {
    this.getActivityList()
  },

  methods: {
    getActivityList() {
      listActivity({
        pageNum: 1,
        pageSize: 10
      }).then(res => {
        console.log('活动列表返回结果：', res)
        this.activityList = res.rows || []
      }).catch(() => {
        this.activityList = []
      })
    },

    goDetail(id) {
      uni.navigateTo({
        url: '/pages/notice/detail?id=' + id
      })
    },

    isActivityStopped(item) {
      return String(item.status) === '1'
    },

    isActivityDeadline(item) {
      if (!item.deadline) {
        return false
      }

      const deadlineTime = new Date(String(item.deadline).replace(/-/g, '/')).getTime()
      const nowTime = new Date().getTime()

      return nowTime > deadlineTime
    },

    isActivityFull(item) {
      const limitCount = Number(item.limitCount || 0)
      const currentCount = Number(item.currentCount || 0)

      return limitCount > 0 && currentCount >= limitCount
    },

    getActivityStatusText(item) {
      const isStopped = this.isActivityStopped(item)
      const isDeadline = this.isActivityDeadline(item)
      const isFull = this.isActivityFull(item)

      if (isStopped || isDeadline) {
        return '截止'
      }

      if (isFull) {
        return '人满'
      }

      return '报名中'
    },

    getActivityStatusClass(item) {
      const statusText = this.getActivityStatusText(item)

      if (statusText === '报名中') {
        return 'status-open'
      }

      if (statusText === '人满') {
        return 'status-full'
      }

      return 'status-end'
    },

    formatTime(time) {
      if (!time) {
        return '未设置'
      }

      return String(time).substring(0, 16)
    },

    formatContent(content) {
      if (!content) {
        return ''
      }

      const text = String(content).replace(/<[^>]+>/g, '')

      if (text.length > 50) {
        return text.substring(0, 50) + '...'
      }

      return text
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background-color: #fff8f2;
  padding: 20rpx;
  box-sizing: border-box;
}

.activity-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 12rpx;
}

.activity-title {
  flex: 1;
  font-size: 32rpx;
  font-weight: bold;
  color: #333333;
  line-height: 44rpx;
  padding-right: 16rpx;
}

.status-tag {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
}

.status-open {
  color: #f26b1d;
  background-color: #fff0e6;
}

.status-full {
  color: #f56c6c;
  background-color: #fff1f0;
}

.status-end {
  color: #909399;
  background-color: #f0f0f0;
}

.activity-content {
  font-size: 26rpx;
  color: #666666;
  line-height: 40rpx;
  margin-bottom: 18rpx;
}

.activity-info {
  background-color: #fff3e8;
  border-radius: 12rpx;
  padding: 16rpx;
}

.info-row {
  font-size: 24rpx;
  color: #666666;
  margin-bottom: 10rpx;
}

.info-row:last-child {
  margin-bottom: 0;
}

.label {
  color: #333333;
  font-weight: bold;
}

.empty {
  text-align: center;
  color: #b8a08f;
  font-size: 28rpx;
  margin-top: 200rpx;
}
</style>