<template>
  <view class="mine-container">
    <!--顶部个人信息栏-->
    <view class="header-section">
      <view class="flex padding justify-between">
        <view class="flex align-center">
          <view v-if="!avatar" class="cu-avatar xl round bg-white">
            <view class="iconfont icon-people text-gray icon"></view>
          </view>

          <image
            v-if="avatar"
            @click="handleToAvatar"
            :src="avatar"
            class="cu-avatar xl round"
            mode="widthFix"
          ></image>

          <view v-if="!name" @click="handleToLogin" class="login-tip">
            点击登录
          </view>

          <view v-if="name" @click="handleToInfo" class="user-info">
            <view class="u_title">
              用户名：{{ name }}
            </view>
          </view>
        </view>

        <view @click="handleToInfo" class="flex align-center right-entry">
          <text>个人信息</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>
    </view>

    <view class="content-section">
      <!-- 我的积分 -->
      <view class="points-card top-points-card" @click="handlePointsRecord">
        <view class="points-left">
          <view class="points-title">我的积分</view>
          <view class="points-value">{{ points }}</view>
        </view>

        <view class="points-right">
          <text>积分明细</text>
          <view class="iconfont icon-right"></view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleOrderRecord">
        <view class="menu-item-box">
          <view class="menu-icon custom-icon">兑</view>
          <view>兑换记录</view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleSignupRecord">
        <view class="menu-item-box">
          <view class="menu-icon custom-icon">报</view>
          <view>报名记录</view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleHelp">
        <view class="menu-item-box">
          <view class="iconfont icon-help menu-icon"></view>
          <view>常见问题</view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleAbout">
        <view class="menu-item-box">
          <view class="iconfont icon-aixin menu-icon"></view>
          <view>关于我们</view>
        </view>
      </view>

      <view class="list-cell list-cell-arrow" @click="handleToSetting">
        <view class="menu-item-box">
          <view class="iconfont icon-setting menu-icon"></view>
          <view>应用设置</view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
import request from '@/utils/request'

export default {
  data() {
    return {
      name: this.$store.state.user.name,
      points: '0.00'
    }
  },

  computed: {
    avatar() {
      return this.$store.state.user.avatar
    }
  },

  onShow() {
    this.getCurrentPoints()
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

    handleToInfo() {
      this.$tab.navigateTo('/pages/mine/info/index')
    },

    handleToEditInfo() {
      this.$tab.navigateTo('/pages/mine/info/edit')
    },

    handleOrderRecord() {
      this.$tab.navigateTo('/pages/mine/orderRecord/index')
    },

    handleSignupRecord() {
      this.$tab.navigateTo('/pages/mine/signupRecord/index')
    },

    handlePointsRecord() {
      this.$tab.navigateTo('/pages/mine/pointsRecord/index')
    },

    handleToSetting() {
      this.$tab.navigateTo('/pages/mine/setting/index')
    },

    handleToLogin() {
      this.$tab.reLaunch('/pages/login')
    },

    handleToAvatar() {
      this.$tab.navigateTo('/pages/mine/avatar/index')
    },

    handleHelp() {
      this.$tab.navigateTo('/pages/mine/help/index')
    },

    handleAbout() {
      this.$tab.navigateTo('/pages/mine/about/index')
    }
  }
}
</script>

<style lang="scss" scoped>
page {
  background-color: #fff8f2;
}

.mine-container {
  width: 100%;
  min-height: 100vh;
  background-color: #fff8f2;
  padding-bottom: 180rpx;
  box-sizing: border-box;

  .header-section {
    padding: 15px 15px 70px 15px;
    background: linear-gradient(135deg, #f6a04d 0%, #f26b1d 100%);
    color: #ffffff;

    .login-tip {
      font-size: 18px;
      margin-left: 10px;
      color: #fffaf5;
    }

    .cu-avatar {
      border: 3px solid rgba(255, 255, 255, 0.75);

      .icon {
        font-size: 40px;
      }
    }

    .user-info {
      margin-left: 15px;

      .u_title {
        font-size: 18px;
        line-height: 30px;
        color: #ffffff;
        font-weight: 600;
      }
    }

    .right-entry {
      color: #fff8f2;
      font-size: 15px;
    }
  }

  .content-section {
    position: relative;
    top: -50px;
    padding-bottom: 80rpx;

    .points-card {
      margin: 15px 15px;
      padding: 22px 18px;
      border-radius: 16rpx;
      background-color: #ffffff;
      display: flex;
      align-items: center;
      justify-content: space-between;

      .points-left {
        .points-title {
          font-size: 14px;
          color: #8a6a55;
          margin-bottom: 8px;
        }

        .points-value {
          font-size: 28px;
          font-weight: bold;
          color: #f26b1d;
        }
      }

      .points-right {
        display: flex;
        align-items: center;
        color: #b08a6a;
        font-size: 13px;

        .icon-right {
          margin-left: 4px;
        }
      }
    }

    .top-points-card {
      min-height: 120rpx;
    }
  }
}

.menu-item-box {
  display: flex;
  align-items: center;
  color: #333333;
}

.menu-icon {
  margin-right: 18rpx;
  color: #f26b1d;
}

.custom-icon {
  width: 30rpx;
  height: 30rpx;
  border-radius: 50%;
  border: 2rpx solid #f26b1d;
  background-color: #ffffff;
  color: #f26b1d;
  font-size: 16rpx;
  font-weight: 400;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
  box-sizing: border-box;
}

.list-cell {
  background-color: #ffffff;
}

.list-cell::after {
  border-bottom: 1px solid #f3e4d8 !important;
}

.list-cell-arrow::before {
  color: #c4a28b !important;
}
</style>