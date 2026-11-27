<template>
  <view class="page">
    <view class="detail-card">
      <view class="item-title">
        {{ formatItemName(order.receivedItems) }}
      </view>

      <view class="detail-row">
        <text class="label">订单号</text>
        <text class="value">{{ order.orderNo || '-' }}</text>
      </view>

      <view class="detail-row">
        <text class="label">兑换数量</text>
        <text class="value">{{ order.quantity || getQuantity(order.receivedItems) }}</text>
      </view>

      <view class="detail-row">
        <text class="label">兑换时间</text>
        <text class="value">{{ formatTime(order.createTime || order.receiveTime) }}</text>
      </view>

      <view class="detail-row">
        <text class="label">领取时间</text>
        <text class="value">{{ order.receiveTime ? formatTime(order.receiveTime) : '未填写' }}</text>
      </view>

      <view class="detail-row">
        <text class="label">领取地点</text>
        <text class="value">{{ order.receiveLocation || '未填写' }}</text>
      </view>

      <view class="detail-row image-row">
        <text class="label">领取照片</text>
        <view class="value">
          <image
            v-if="order.receivePhoto"
            class="receive-photo"
            :src="formatImage(order.receivePhoto)"
            mode="aspectFill"
            @click="previewImage(order.receivePhoto)"
          ></image>
          <text v-else>无</text>
        </view>
      </view>

      <view class="detail-row">
        <text class="label">订单状态</text>
        <text class="status-tag" :class="getStatusClass(order.orderStatus)">
          {{ getStatusText(order.orderStatus) }}
        </text>
      </view>

      <view class="detail-row">
        <text class="label">消耗积分</text>
        <text class="points">{{ getCostPoints(order.remark) }}</text>
      </view>

      <view class="remark-box">
        <view class="remark-title">备注</view>
        <view class="remark-content">
          {{ order.remark || '无' }}
        </view>
      </view>
    </view>

    <view class="receive-btn-box" v-if="String(order.orderStatus) === '0'">
      <button class="receive-btn" @click="confirmReceive">
        确认领取
      </button>
    </view>
  </view>
</template>

<script>
import config from '@/config'
import request from '@/utils/request'

export default {
  data() {
    return {
      order: {}
    }
  },

  onLoad(options) {
    if (options.data) {
      try {
        this.order = JSON.parse(decodeURIComponent(options.data))
      } catch (e) {
        this.order = {}
        this.$modal.showToast('订单数据解析失败')
      }
    }
  },

  methods: {
    confirmReceive() {
      uni.showModal({
        title: '确认领取',
        content: '请确认你已经领取该物资。确认后订单状态会变为已领取，避免误触。',
        confirmText: '确认领取',
        cancelText: '取消',
        success: res => {
          if (res.confirm) {
            this.receiveOrder()
          }
        }
      })
    },

    receiveOrder() {
      if (!this.order.orderId) {
        this.$modal.showToast('没有获取到订单ID')
        return
      }

      request({
        url: '/system/points/exchange/receive/' + this.order.orderId,
        method: 'put'
      }).then(() => {
        this.$modal.showToast('领取成功')

        this.order.orderStatus = '1'
        this.order.receiveTime = this.formatNowTime()

        // 保持在当前详情页，不跳回上一页
      }).catch(() => {
        this.$modal.showToast('领取失败')
      })
    },

    formatNowTime() {
      const date = new Date()
      const y = date.getFullYear()
      const m = String(date.getMonth() + 1).padStart(2, '0')
      const d = String(date.getDate()).padStart(2, '0')
      const h = String(date.getHours()).padStart(2, '0')
      const min = String(date.getMinutes()).padStart(2, '0')
      const s = String(date.getSeconds()).padStart(2, '0')

      return `${y}-${m}-${d} ${h}:${min}:${s}`
    },

    formatItemName(receivedItems) {
      if (!receivedItems) {
        return '兑换物品'
      }

      return receivedItems
    },

    getQuantity(receivedItems) {
      if (!receivedItems) {
        return 1
      }

      const match = String(receivedItems).match(/×\s*(\d+)/)

      if (match && match[1]) {
        return match[1]
      }

      return 1
    },

    formatTime(time) {
      if (!time) {
        return '未填写'
      }

      return String(time).substring(0, 19)
    },

    getCostPoints(remark) {
      if (!remark) {
        return '0'
      }

      const match = String(remark).match(/消耗积分[:：]\s*([0-9.]+)/)

      if (match && match[1]) {
        return match[1]
      }

      return remark
    },

    getStatusText(status) {
      if (String(status) === '0') {
        return '待领取'
      }

      if (String(status) === '1') {
        return '已领取'
      }

      if (String(status) === '2') {
        return '已取消'
      }

      return '未知'
    },

    getStatusClass(status) {
      if (String(status) === '0') {
        return 'status-wait'
      }

      if (String(status) === '1') {
        return 'status-done'
      }

      if (String(status) === '2') {
        return 'status-cancel'
      }

      return 'status-unknown'
    },

    formatImage(url) {
      if (!url) {
        return ''
      }

      if (url.indexOf('http://') === 0 || url.indexOf('https://') === 0) {
        return url
      }

      return config.baseUrl + url
    },

    previewImage(url) {
      if (!url) {
        return
      }

      const imageUrl = this.formatImage(url)

      uni.previewImage({
        urls: [imageUrl],
        current: imageUrl
      })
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

.detail-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 24rpx;
}

.item-title {
  font-size: 34rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 30rpx;
}

.detail-row {
  min-height: 84rpx;
  border-bottom: 1px solid #eeeeee;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.label {
  font-size: 28rpx;
  color: #666666;
}

.value {
  flex: 1;
  text-align: right;
  font-size: 28rpx;
  color: #333333;
  margin-left: 30rpx;
  word-break: break-all;
}

.image-row {
  align-items: flex-start;
  padding: 18rpx 0;
}

.receive-photo {
  width: 160rpx;
  height: 160rpx;
  border-radius: 12rpx;
  background-color: #f2f2f2;
}

.status-tag {
  font-size: 24rpx;
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
}

.status-wait {
  color: #ff9900;
  background-color: #fff4e5;
}

.status-done {
  color: #19be6b;
  background-color: #e8f8f0;
}

.status-cancel {
  color: #909399;
  background-color: #f0f0f0;
}

.status-unknown {
  color: #999999;
  background-color: #f5f5f5;
}

.points {
  color: #f56c6c;
  font-size: 28rpx;
  font-weight: bold;
}

.remark-box {
  padding-top: 24rpx;
}

.remark-title {
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
  margin-bottom: 16rpx;
}

.remark-content {
  font-size: 28rpx;
  color: #666666;
  line-height: 44rpx;
}

.receive-btn-box {
  margin: 30rpx 0 60rpx;
}

.receive-btn {
  width: 100%;
  height: 88rpx;
  line-height: 88rpx;
  background-color: #f26b1d;
  color: #ffffff;
  font-size: 32rpx;
  border-radius: 44rpx;
}

.receive-btn::after {
  border: none;
}
</style>