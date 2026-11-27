<template>
  <view class="page">
    <!-- 兑换记录 -->
    <view class="section">
      <view class="section-header" @click="goList('exchange')">
        <view class="section-title">
          <view class="title-line"></view>
          <text>兑换记录</text>
        </view>
        <view class="section-more">
          查看全部 >
        </view>
      </view>

      <view
        class="record-card"
        v-for="item in exchangeDisplayList"
        :key="item.orderId"
        @click="goDetail(item)"
      >
        <image
          class="item-image"
          :src="formatImage(item.receivePhoto)"
          mode="aspectFill"
          v-if="item.receivePhoto"
        ></image>

        <view class="item-info">
          <view class="title-row">
            <view class="item-title">{{ formatItemName(item.receivedItems) }}</view>
            <view class="status-tag" :class="getStatusClass(item.orderStatus)">
              {{ getStatusText(item.orderStatus) }}
            </view>
          </view>

          <view class="item-row">
            兑换时间：{{ formatTime(item.createTime || item.receiveTime) }}
          </view>

          <view class="item-points">
            消耗积分：{{ getCostPoints(item.remark) }}
          </view>
        </view>

        <view class="right-arrow">›</view>
      </view>

      <view v-if="exchangeList.length === 0" class="empty-small">
        暂无兑换记录
      </view>
    </view>

    <!-- 慰问记录 -->
    <view class="section">
      <view class="section-header" @click="goList('care')">
        <view class="section-title">
          <view class="title-line"></view>
          <text>慰问记录</text>
        </view>
        <view class="section-more">
          查看全部 >
        </view>
      </view>

      <view
        class="record-card"
        v-for="item in careDisplayList"
        :key="item.orderId"
        @click="goDetail(item)"
      >
        <image
          class="item-image"
          :src="formatImage(item.receivePhoto)"
          mode="aspectFill"
          v-if="item.receivePhoto"
        ></image>

        <view class="item-info">
          <view class="title-row">
            <view class="item-title">{{ formatItemName(item.receivedItems) }}</view>
            <view class="status-tag" :class="getStatusClass(item.orderStatus)">
              {{ getStatusText(item.orderStatus) }}
            </view>
          </view>

          <view class="item-row">
            慰问时间：{{ formatTime(item.receiveTime || item.createTime) }}
          </view>

          <view class="item-row">
            志愿者：{{ formatText(item.distributorName) }}
          </view>
        </view>

        <view class="right-arrow">›</view>
      </view>

      <view v-if="careList.length === 0" class="empty-small">
        暂无慰问记录
      </view>
    </view>

    <view v-if="recordList.length === 0" class="empty">
      暂无记录
    </view>
  </view>
</template>

<script>
import request from '@/utils/request'
import config from '@/config'

export default {
  data() {
    return {
      recordList: []
    }
  },

  computed: {
    exchangeList() {
      return this.recordList.filter(item => this.isExchangeOrder(item))
    },

    careList() {
      return this.recordList.filter(item => this.isCareOrder(item))
    },

    exchangeDisplayList() {
      return this.exchangeList.slice(0, 3)
    },

    careDisplayList() {
      return this.careList.slice(0, 3)
    }
  },

  onShow() {
    this.getRecordList()
  },

  methods: {
    getRecordList() {
      const storeUser = this.$store.state.user || {}
      const storageUserInfo = uni.getStorageSync('userInfo') || {}
      const storageUser = uni.getStorageSync('user') || {}

      const userId =
        storeUser.userId ||
        storeUser.id ||
        storageUserInfo.userId ||
        storageUserInfo.id ||
        storageUser.userId ||
        storageUser.id ||
        uni.getStorageSync('userId')

      if (!userId) {
        this.$modal.showToast('没有获取到用户ID')
        return
      }

      request({
        url: '/system/points/exchange/list/' + userId,
        method: 'get'
      }).then(res => {
        const list = res.data || []

        this.recordList = list.sort((a, b) => {
          const timeA = new Date(String(a.createTime || a.receiveTime || '').replace(/-/g, '/')).getTime()
          const timeB = new Date(String(b.createTime || b.receiveTime || '').replace(/-/g, '/')).getTime()

          return timeB - timeA
        })
      }).catch(() => {
        this.recordList = []
      })
    },

    goList(type) {
      this.$tab.navigateTo('/pages/mine/orderRecord/list?type=' + type)
    },

    goDetail(item) {
      const data = encodeURIComponent(JSON.stringify(item))
      this.$tab.navigateTo('/pages/mine/orderRecord/detail?data=' + data)
    },

    isExchangeOrder(item) {
      if (!item) {
        return false
      }

      const orderNo = item.orderNo || ''
      const distributorName = item.distributorName || ''

      return orderNo.indexOf('EX') === 0 || distributorName === '线上兑换'
    },

    isCareOrder(item) {
      if (!item) {
        return false
      }

      return !this.isExchangeOrder(item)
    },

    formatItemName(receivedItems) {
      if (!receivedItems) {
        return '物资'
      }

      return receivedItems
    },

    formatText(value) {
      if (value === null || value === undefined || value === '') {
        return '未填写'
      }

      return String(value)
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

      return '0'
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
    }
  }
}
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background-color: #fff8f2;
  padding: 20rpx;
  box-sizing: border-box;
}

.section {
  margin-bottom: 28rpx;
}

.section-header {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 22rpx 24rpx;
  margin-bottom: 16rpx;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.section-title {
  display: flex;
  align-items: center;
  font-size: 34rpx;
  font-weight: bold;
  color: #333333;
}

.title-line {
  width: 8rpx;
  height: 34rpx;
  background-color: #f26b1d;
  border-radius: 8rpx;
  margin-right: 14rpx;
}

.section-more {
  font-size: 26rpx;
  color: #b06b3c;
}

.record-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 18rpx;
  display: flex;
  align-items: center;
}

.item-image {
  width: 140rpx;
  height: 140rpx;
  border-radius: 12rpx;
  background-color: #f2f2f2;
  margin-right: 20rpx;
}

.item-info {
  flex: 1;
  min-width: 0;
}

.title-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 14rpx;
}

.item-title {
  flex: 1;
  font-size: 32rpx;
  font-weight: bold;
  color: #333333;
  padding-right: 16rpx;
  line-height: 44rpx;
}

.status-tag {
  flex-shrink: 0;
  font-size: 22rpx;
  padding: 6rpx 14rpx;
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

.item-row {
  font-size: 26rpx;
  color: #666666;
  line-height: 40rpx;
  margin-bottom: 6rpx;
}

.item-points {
  font-size: 26rpx;
  color: #f56c6c;
  line-height: 40rpx;
}

.right-arrow {
  font-size: 46rpx;
  color: #cccccc;
  padding-left: 12rpx;
}

.empty-small {
  text-align: center;
  color: #b8a08f;
  font-size: 26rpx;
  padding: 30rpx 0;
}

.empty {
  text-align: center;
  color: #999999;
  margin-top: 200rpx;
  font-size: 28rpx;
}
</style>