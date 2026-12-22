<template>
  <div class="container">
    <h2 class="homeTitle">
      今日数据<i> <!-- {{ days[1] }} --> </i
      ><span><router-link to="statistics">详细数据</router-link></span>
    </h2>
    <div class="overviewBox">
      <ul>
        <li>
          <p class="tit">营业额</p>
          <p class="num">
            ¥1000
            <!-- {{ overviewData.turnover }} -->
          </p>
        </li>
        <li>
          <p class="tit">有效订单</p>
          <p class="num">
            10
            <!-- {{ overviewData.validOrderCount }} -->
          </p>
        </li>
        <li>
          <p class="tit">订单完成率</p>
          <p class="num">
            100%
            <!-- {{ (overviewData.orderCompletionRate * 100).toFixed(0) }}% -->
          </p>
        </li>
        <li>
          <p class="tit">平均客单价</p>
          <p class="num">
            ¥100
            <!-- {{ overviewData.unitPrice }} -->
          </p>
        </li>

        <li>
          <p class="tit">新增用户</p>
          <p class="num">
            10
            <!-- {{ overviewData.newUsers }} -->
          </p>
        </li>
      </ul>
    </div>
  </div>
</template>
<script setup></script>
