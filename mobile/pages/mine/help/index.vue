<template>
  <view class="help-container">
    <view
      v-for="(item, findex) in list"
      :key="findex"
      class="list-title"
    >
      <view class="text-title">
        <view :class="item.icon"></view>
        {{ item.title }}
      </view>

      <view class="childList">
        <view
          v-for="(child, zindex) in item.childList"
          :key="zindex"
          class="question"
          hover-class="hover"
          @click="handleText(child)"
        >
          <view class="text-item">{{ child.title }}</view>
          <view class="line" v-if="zindex !== item.childList.length - 1"></view>
        </view>
      </view>
    </view>
  </view>
</template>

<script>
export default {
  data() {
    return {
      list: [
        {
          icon: 'iconfont icon-help',
          title: '积分问题',
          childList: [
            {
              title: '积分有什么用？',
              content: '积分可以用于兑换平台中的公益物资，例如食品、饮料、生活用品等。'
            },
            {
              title: '我的积分在哪里查看？',
              content: '请点击底部导航栏的[我的]，在[我的积分]区域可以查看当前可用积分。'
            },
            {
              title: '积分为什么会减少？',
              content: '当你兑换物资成功后，系统会按照兑换数量和物资所需积分自动扣除对应积分。'
            },
            {
              title: '积分明细在哪里查看？',
              content: '请点击[我的]页面中的[积分明细]，可以查看积分增加、扣除等记录。'
            }
          ]
        },
        {
          icon: 'iconfont icon-help',
          title: '物资兑换问题',
          childList: [
            {
              title: '如何兑换物资？',
              content: '请点击首页的[积分兑换]，进入兑换物资页面后选择需要兑换的物资，进入商品详情，选择规格和数量，点击[立即兑换]并确认信息后即可兑换。'
            },
            {
              title: '为什么无法兑换物资？',
              content: '可能原因包括：积分不足、库存不足、没有选择规格、兑换数量超过库存，或者当前账号未登录。'
            },
            {
              title: '兑换成功后在哪里查看？',
              content: '兑换成功后可以在[我的] - [兑换记录]中查看，也可以进入兑换详情查看订单状态、兑换时间、消耗积分等信息。'
            },
            {
              title: '兑换后库存会变化吗？',
              content: '会。兑换成功后，系统会自动扣减对应物资或规格的库存数量。'
            }
          ]
        },
        {
          icon: 'iconfont icon-help',
          title: '兑换记录问题',
          childList: [
            {
              title: '兑换记录里显示什么？',
              content: '兑换记录会显示兑换物资名称、规格、数量、兑换时间、消耗积分和订单状态等信息。'
            },
            {
              title: '订单状态是什么意思？',
              content: '待领取表示已经兑换成功但还没有领取；已领取表示物资已经领取完成；已取消表示该兑换记录已经取消。'
            },
            {
              title: '领取时间和领取地点为什么显示未填写？',
              content: '这是因为工作人员还没有在后台填写领取信息。等后台更新后，App端会显示对应的领取时间和领取地点。'
            },
            {
              title: '领取照片显示无是什么意思？',
              content: '表示当前兑换记录还没有上传领取照片。如果工作人员上传了领取照片，详情页会显示对应图片。'
            }
          ]
        },
        {
          icon: 'iconfont icon-community',
          title: '公益活动问题',
          childList: [
            {
              title: '在哪里查看公益活动？',
              content: '请点击首页的[公益服务]，可以查看当前发布的公益活动列表。'
            },
            {
              title: '如何报名活动？',
              content: '进入公益活动详情页后，如果活动仍在报名中且人数未满，可以点击报名按钮进行报名。'
            },
            {
              title: '为什么不能报名活动？',
              content: '可能原因包括：活动人数已满、活动已截止、你已经报名过该活动，或者当前账号未登录。'
            },
            {
              title: '报名后可以重复报名吗？',
              content: '不可以。为了避免重复报名，同一个用户对同一个活动只能报名一次。'
            }
          ]
        },
        {
          icon: 'iconfont icon-user',
          title: '账号问题',
          childList: [
            {
              title: '如何修改头像？',
              content: '请点击[我的]页面中的头像，进入头像修改页面后选择图片并提交即可。'
            },
            {
              title: '如何修改登录密码？',
              content: '请点击[我的] - [应用设置] - [修改密码]，按照提示输入旧密码和新密码即可修改。'
            },
            {
              title: '如何退出登录？',
              content: '请点击[我的] - [应用设置] - [退出登录]，确认后即可退出当前账号。'
            }
          ]
        }
      ]
    }
  },

  methods: {
    handleText(item) {
      this.$tab.navigateTo(
        `/pages/common/textview/index?title=${encodeURIComponent(item.title)}&content=${encodeURIComponent(item.content)}`
      )
    }
  }
}
</script>

<style lang="scss" scoped>
page {
  background-color: #f8f8f8;
}

.help-container {
  min-height: 100vh;
  padding: 30rpx;
  padding-bottom: 160rpx;
  box-sizing: border-box;
}

.list-title {
  margin-bottom: 30rpx;
}

.childList {
  background: #ffffff;
  box-shadow: 0 0 10rpx rgba(193, 193, 193, 0.2);
  border-radius: 16rpx;
  margin-top: 12rpx;
  overflow: hidden;
}

.line {
  width: 100%;
  height: 1rpx;
  background-color: #f5f5f5;
}

.text-title {
  display: flex;
  align-items: center;
  color: #303133;
  font-size: 34rpx;
  font-weight: bold;
  margin-left: 10rpx;

  .iconfont {
    font-size: 34rpx;
    margin-right: 12rpx;
    color: #2f7cff;
  }
}

.text-item {
  font-size: 30rpx;
  padding: 26rpx;
  line-height: 44rpx;
  color: #606266;
}

.question {
  color: #606266;
  font-size: 28rpx;
}

.hover {
  background-color: #f5f7fa;
}
</style>