<template>
  <view class="container">
    <uni-list>
      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'person-filled' }"
        title="昵称"
        :rightText="formatText(user.nickName)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'phone-filled' }"
        title="手机号码"
        :rightText="formatText(user.phonenumber)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'person-filled' }"
        title="性别"
        :rightText="formatSex(user.sex)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'location-filled' }"
        title="所在社区"
        :rightText="formatText(user.communityName)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'location-filled' }"
        title="详细住址"
        :rightText="formatText(user.detailAddress)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'staff-filled' }"
        title="人员分类"
        :rightText="formatText(user.personType)"
      />

      <uni-list-item
        showExtraIcon="true"
        :extraIcon="{ type: 'calendar-filled' }"
        title="创建日期"
        :rightText="formatTime(user.createTime)"
      />
    </uni-list>
  </view>
</template>

<script>
import { getUserProfile } from "@/api/system/user"

export default {
  data() {
    return {
      user: {}
    }
  },

  onLoad() {
    this.getUser()
  },

  onShow() {
    this.getUser()
  },

  methods: {
    getUser() {
      getUserProfile().then(response => {
        this.user = response.data || {}
      })
    },

    formatText(value) {
      if (value === null || value === undefined || value === '') {
        return '未设置'
      }

      return String(value)
    },

    formatSex(value) {
      if (String(value) === '0') {
        return '男'
      }

      if (String(value) === '1') {
        return '女'
      }

      if (String(value) === '2') {
        return '未知'
      }

      return '未设置'
    },

    formatTime(value) {
      if (!value) {
        return '未设置'
      }

      return String(value).substring(0, 19)
    }
  }
}
</script>

<style lang="scss">
page {
  background-color: #ffffff;
}

.container {
  min-height: 100vh;
  background-color: #ffffff;
}
</style>