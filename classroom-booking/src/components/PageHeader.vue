<template>
  <div class="page-header">
    <div>
      <div class="page-label">{{ label }}</div>
      <h1 class="page-title">{{ title }}</h1>
    </div>
    <slot />
  </div>
</template>

<script setup>
defineProps({ title: String, label: String })
</script>

<style scoped>
.page-header {
  display: flex; align-items: flex-end; justify-content: space-between;
  margin-bottom: 28px;
  padding-bottom: 20px;
  border-bottom: 1px solid var(--border);
}
.page-label { font-size: 11px; color: var(--ink-muted); letter-spacing: 0.08em; text-transform: uppercase; margin-bottom: 4px; }
.page-title { font-size: 22px; font-weight: 700; color: var(--ink); }
</style>