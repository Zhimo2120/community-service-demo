<template>
  <view class="page">
    <view class="activity-card">
      <view class="activity-title">{{ activity.title }}</view>

      <view class="activity-content">
        {{ activity.content }}
      </view>

      <view class="info-box">
        <view class="info-row">
          <text class="label">活动时间：</text>
          <text>{{ formatTime(activity.activityTime) }}</text>
        </view>

        <view class="info-row">
          <text class="label">活动地点：</text>
          <text>{{ activity.location || '未设置' }}</text>
        </view>

        <view class="info-row">
          <text class="label">报名截止：</text>
          <text>{{ formatTime(activity.deadline) }}</text>
        </view>

        <view class="info-row">
          <text class="label">人数限制：</text>
          <text>{{ activity.limitCount || 0 }} 人</text>
        </view>

        <view class="info-row">
          <text class="label">当前报名：</text>
          <text>{{ activity.currentCount || 0 }} 人</text>
        </view>

        <view class="info-row">
          <text class="label">活动状态：</text>
          <text :class="activityStatusClass">{{ activityStatusText }}</text>
        </view>

        <view class="info-row">
          <text class="label">社区联系人：</text>
          <text>{{ activity.communityContact || '未设置' }}</text>
        </view>

        <view class="info-row">
          <text class="label">联系人电话：</text>
          <text>{{ activity.communityContactPhone || '未设置' }}</text>
        </view>

        <view class="info-row">
          <text class="label">活动提供方：</text>
          <text>{{ activity.providerName || '未设置' }}</text>
        </view>

        <view class="info-row">
          <text class="label">提供方电话：</text>
          <text>{{ activity.providerPhone || '未设置' }}</text>
        </view>
      </view>

      <view class="remark-title">备注</view>
      <view class="remark-text">{{ activity.remark || '暂无备注' }}</view>
    </view>

    <view class="bottom-bar">
      <button
        v-if="isSigned"
        class="signed-btn"
        disabled
      >
        已报名
      </button>

      <button
        v-else
        class="signup-btn"
        :class="{ disabled: isDeadline || isFull || isStopped }"
        :disabled="isDeadline || isFull || isStopped"
        @click="handleSignup"
      >
        {{ signupButtonText }}
      </button>
    </view>
  </view>
</template>

<script>
import { getActivity, signupActivity as signupActivityApi, listActivitySignup } from '@/api/activity'

export default {
  data() {
    return {
      activityId: null,
      activity: {},
      isSigned: false
    }
  },

  computed: {
    isDeadline() {
      if (!this.activity.deadline) {
        return false
      }

      const deadlineTime = new Date(String(this.activity.deadline).replace(/-/g, '/')).getTime()
      const nowTime = new Date().getTime()

      return nowTime > deadlineTime
    },

    isFull() {
      const limitCount = Number(this.activity.limitCount || 0)
      const currentCount = Number(this.activity.currentCount || 0)

      return limitCount > 0 && currentCount >= limitCount
    },

    isStopped() {
      return String(this.activity.status) === '1'
    },

    activityStatusText() {
      if (this.isStopped) {
        return '活动已停用'
      }

      if (this.isDeadline && this.isFull) {
        return '已截止且人数已满'
      }

      if (this.isDeadline && !this.isFull) {
        return '已截止但人数未满'
      }

      if (!this.isDeadline && this.isFull) {
        return '人数已满'
      }

      return '报名中'
    },

    activityStatusClass() {
      if (this.isStopped) {
        return 'status-gray'
      }

      if (this.isDeadline && this.isFull) {
        return 'status-red'
      }

      if (this.isDeadline && !this.isFull) {
        return 'status-orange'
      }

      if (!this.isDeadline && this.isFull) {
        return 'status-red'
      }

      return 'status-green'
    },

    signupButtonText() {
      if (this.isStopped) {
        return '活动已停用'
      }

      if (this.isDeadline && this.isFull) {
        return '已截止且人数已满'
      }

      if (this.isDeadline && !this.isFull) {
        return '已截止但人数未满'
      }

      if (!this.isDeadline && this.isFull) {
        return '人数已满'
      }

      return '立即报名'
    }
  },

  onLoad(options) {
    this.activityId = Number(options.id)

    if (!this.activityId) {
      uni.showToast({
        title: '活动ID不存在',
        icon: 'none'
      })
      return
    }

    this.getActivityDetail()
    this.checkSignupStatus()
  },

  onShow() {
    if (this.activityId) {
      this.getActivityDetail()
      this.checkSignupStatus()
    }
  },

  methods: {
    getActivityDetail() {
      getActivity(this.activityId).then(res => {
        this.activity = res.data || {}
      })
    },

    checkSignupStatus() {
      const user = this.getCurrentUser()

      if (!user.userId) {
        this.isSigned = false
        return
      }

      listActivitySignup({
        activityId: this.activityId,
        userId: user.userId
      }).then(res => {
        const list = res.rows || []
        this.isSigned = list.length > 0
      }).catch(() => {
        this.isSigned = false
      })
    },

    formatTime(time) {
      if (!time) {
        return '未设置'
      }

      return String(time).substring(0, 16)
    },

    getCurrentUser() {
      const user = this.$store && this.$store.state && this.$store.state.user
        ? this.$store.state.user
        : {}

      return {
        userId: user.id || user.userId,
        userName: user.name,
        phone: user.phonenumber || user.phone || ''
      }
    },

    handleSignup() {
      console.log('点击了报名按钮')

      if (this.isStopped) {
        uni.showToast({
          title: '活动已停用，无法报名',
          icon: 'none'
        })
        return
      }

      if (this.isDeadline && this.isFull) {
        uni.showToast({
          title: '活动已截止且人数已满，无法报名',
          icon: 'none'
        })
        return
      }

      if (this.isDeadline && !this.isFull) {
        uni.showToast({
          title: '活动已截止，无法报名',
          icon: 'none'
        })
        return
      }

      if (!this.isDeadline && this.isFull) {
        uni.showToast({
          title: '活动人数已满，无法报名',
          icon: 'none'
        })
        return
      }

      const user = this.getCurrentUser()

      console.log('当前用户：', user)

      if (!user.userId) {
        uni.showToast({
          title: '请先登录后再报名',
          icon: 'none'
        })
        return
      }

      signupActivityApi({
        activityId: this.activityId,
        userId: user.userId,
        userName: user.userName || '未填写姓名',
        phone: user.phone || '',
        status: '0'
      }).then(res => {
        console.log('报名返回结果：', res)

        this.isSigned = true

        uni.showToast({
          title: res.msg || '报名成功',
          icon: 'success'
        })

        this.getActivityDetail()
        this.checkSignupStatus()
      }).catch(err => {
        console.log('报名失败：', err)

        const msg = err.msg || err.message || '报名失败'

        if (msg.includes('已经报名') || msg.includes('不能重复报名')) {
          this.isSigned = true

          uni.showToast({
            title: '已报名',
            icon: 'none'
          })

          this.getActivityDetail()
          this.checkSignupStatus()
          return
        }

        uni.showToast({
          title: msg,
          icon: 'none'
        })

        this.getActivityDetail()
        this.checkSignupStatus()
      })
    }
  }
}
</script>

<style>
.page {
  min-height: 100vh;
  background-color: #f5f6f7;
  padding: 20rpx;
  padding-bottom: 140rpx;
  box-sizing: border-box;
}

.activity-card {
  background-color: #ffffff;
  border-radius: 16rpx;
  padding: 28rpx;
}

.activity-title {
  font-size: 36rpx;
  font-weight: bold;
  color: #333333;
  line-height: 50rpx;
  margin-bottom: 24rpx;
}

.activity-content {
  font-size: 28rpx;
  color: #555555;
  line-height: 46rpx;
  margin-bottom: 30rpx;
}

.info-box {
  background-color: #f5f7fb;
  border-radius: 12rpx;
  padding: 20rpx;
}

.info-row {
  font-size: 26rpx;
  color: #333333;
  margin-bottom: 16rpx;
}

.info-row:last-child {
  margin-bottom: 0;
}

.label {
  font-weight: bold;
}

.status-green {
  color: #19be6b;
  font-weight: bold;
}

.status-orange {
  color: #ff9900;
  font-weight: bold;
}

.status-red {
  color: #fa3534;
  font-weight: bold;
}

.status-gray {
  color: #909399;
  font-weight: bold;
}

.remark-title {
  margin-top: 30rpx;
  font-size: 30rpx;
  font-weight: bold;
  color: #333333;
}

.remark-text {
  margin-top: 16rpx;
  font-size: 26rpx;
  color: #666666;
  line-height: 42rpx;
}

.bottom-bar {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  height: 120rpx;
  background-color: #ffffff;
  padding: 20rpx;
  box-sizing: border-box;
}

.signup-btn {
  height: 80rpx;
  line-height: 80rpx;
  background-color: #2f7cff;
  color: #ffffff;
  border-radius: 40rpx;
  font-size: 30rpx;
}

.signup-btn.disabled {
  background-color: #cccccc;
  color: #ffffff;
}

.signed-btn {
  height: 80rpx;
  line-height: 80rpx;
  background-color: #ffffff;
  color: #2f7cff;
  border: 1px solid #2f7cff;
  border-radius: 40rpx;
  font-size: 30rpx;
}
</style>