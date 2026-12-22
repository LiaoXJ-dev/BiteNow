<template>
  <div class="container">
    <h2 class="homeTitle">
      订单管理
      <span>订单明细</span>
    </h2>
    <div class="orderviewBox">
      <ul>
        <li>
          <span class="status">
            <i class="iconfont icon-waiting">待接单</i>
          </span>
          <span class="num tip">
            <router-link to="">10</router-link>
          </span>
        </li>
        <li>
          <span class="status">
            <i class="iconfont icon-staySway">待派送</i>
          </span>
          <span class="num tip">
            <router-link to="">5</router-link>
          </span>
        </li>
        <li>
          <span class="status">
            <i class="iconfont icon-complete">已完成</i>
          </span>
          <span class="num">
            <router-link to="/order?status=5">5</router-link>
          </span>
        </li>
        <li>
          <span class="status">
            <i class="iconfont icon-cancel">已取消</i>
          </span>
          <span class="num">
            <router-link to="/order?status=6">5</router-link>
          </span>
        </li>
        <li>
          <span class="status">
            <i class="iconfont icon-all">全部订单</i>
          </span>
          <span class="num">
            <router-link to="/order">9</router-link>
          </span>
        </li>
      </ul>
    </div>
  </div>
</template>

<script setup></script>
