<template>
  <view class="page">
    <view class="points-card">
      <view class="points-title">当前积分</view>
      <view class="points-value">{{ points }}</view>
    </view>

    <view class="record-section">
      <view class="section-title">积分明细</view>

      <view
        class="record-item"
        v-for="item in recordList"
        :key="item.recordId"
      >
        <view class="record-left">
          <view class="record-title">
            {{ item.sourceDesc || getSourceText(item.sourceType) }}
          </view>
          <view class="record-time">
            {{ formatTime(item.createTime) }}
          </view>
          <view class="record-remark" v-if="item.remark">
            {{ item.remark }}
          </view>
        </view>

        <view
          class="record-points"
          :class="getChangeClass(item.changeType)"
        >
          {{ getChangeSymbol(item.changeType) }}{{ formatPoints(item.changePoints) }}
        </view>
      </view>

      <view v-if="recordList.length === 0" class="empty">
        暂无积分明细记录
      </view>
    </view>
  </view>
</template>

<script>
import request from '@/utils/request'

export default {
  data() {
    return {
      points: '0.00',
      recordList: []
    }
  },

  onShow() {
    this.getCurrentPoints()
    this.getPointsRecordList()
  },

  methods: {
    getCurrentUserId() {
      const storeUser = this.$store.state.user || {}
      const storageUserInfo = uni.getStorageSync('userInfo') || {}
      const storageUser = uni.getStorageSync('user') || {}

      return storeUser.userId ||
        storeUser.id ||
        storageUserInfo.userId ||
        storageUserInfo.id ||
        storageUser.userId ||
        storageUser.id ||
        uni.getStorageSync('userId')
    },

    getCurrentPoints() {
      const userId = this.getCurrentUserId()

      if (!userId) {
        this.points = '0.00'
        this.$modal.showToast('没有获取到用户ID')
        return
      }

      request({
        url: '/system/points/app/current/' + userId,
        method: 'get'
      }).then(res => {
        const data = res.data || {}
        const points = data.points == null ? 0 : data.points
        this.points = Number(points).toFixed(2)
      }).catch(() => {
        this.points = '0.00'
      })
    },

    getPointsRecordList() {
      const userId = this.getCurrentUserId()

      if (!userId) {
        this.recordList = []
        return
      }

      request({
        url: '/system/points/app/record/list/' + userId,
        method: 'get'
      }).then(res => {
        this.recordList = res.data || []
      }).catch(() => {
        this.recordList = []
      })
    },

    getChangeSymbol(changeType) {
      if (changeType === 'add') {
        return '+'
      }

      if (changeType === 'deduct') {
        return '-'
      }

      return ''
    },

    getChangeClass(changeType) {
      if (changeType === 'add') {
        return 'points-add'
      }

      if (changeType === 'deduct') {
        return 'points-deduct'
      }

      return 'points-normal'
    },

    getSourceText(sourceType) {
      if (sourceType === 'monthly') {
        return '每月积分发放'
      }

      if (sourceType === 'excel') {
        return 'Excel导入发放'
      }

      if (sourceType === 'exchange') {
        return '兑换物品'
      }

      if (sourceType === 'manual') {
        return '后台调整'
      }

      return '积分变化'
    },

    formatPoints(points) {
      if (points == null) {
        return '0.00'
      }

      return Number(points).toFixed(2)
    },

    formatTime(time) {
      if (!time) {
        return ''
      }

      return String(time).substring(0, 19)
    }
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background-color: #f5f6f7;
  padding: 20rpx;
  box-sizing: border-box;
}

.points-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 36rpx 28rpx;
  margin-bottom: 24rpx;
}

.points-title {
  font-size: 28rpx;
  color: #666666;
  margin-bottom: 16rpx;
}

.points-value {
  font-size: 52rpx;
  font-weight: bold;
  color: #ff9900;
}

.record-section {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 28rpx;
}

.section-title {
  font-size: 32rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 30rpx;
}

.record-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #eeeeee;
}

.record-item:last-child {
  border-bottom: none;
}

.record-left {
  flex: 1;
  padding-right: 20rpx;
}

.record-title {
  font-size: 28rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 10rpx;
}

.record-time {
  font-size: 24rpx;
  color: #999999;
}

.record-remark {
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #666666;
}

.record-points {
  font-size: 32rpx;
  font-weight: bold;
}

.points-add {
  color: #19be6b;
}

.points-deduct {
  color: #f56c6c;
}

.points-normal {
  color: #333333;
}

.empty {
  text-align: center;
  color: #999999;
  font-size: 28rpx;
  padding: 80rpx 0;
}
</style>




<!--打包H5格式，本地部署nginx（外包系统），浏览器访问，（7285）-->

