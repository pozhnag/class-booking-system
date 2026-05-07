/**
 * 智能推荐逻辑：根据用户历史记录对教室进行排序
 * @param {Array} rooms - 搜索出的原始教室列表
 * @param {Array} history - 用户历史预约记录 (来自 MyBookings)
 * @param {Object} currentSearch - 当前搜索条件 (楼栋、人数等)
 */
export const rankRooms = (rooms, history, currentSearch) => {
  // 1. 统计用户最常去的楼栋
  const buildingCounts = history.reduce((acc, curr) => {
    acc[curr.building] = (acc[curr.building] || 0) + 1;
    return acc;
  }, {});

  return rooms.map(room => {
    let score = 0;

    // 维度 A：地理偏好 (权重 40%)
    // 如果是用户最常去的楼栋，加分
    if (buildingCounts[room.building]) {
      score += buildingCounts[room.building] * 10;
    }

    // 维度 B：容量精准匹配 (权重 30%)
    // 教室容量越接近申请人数且略大于申请人数，分数越高
    const diff = room.capacity - currentSearch.minCapacity;
    if (diff >= 0 && diff <= 10) score += 30; // 完美匹配
    else if (diff > 10 && diff <= 30) score += 15; // 稍微偏大

    // 维度 C：设备加分 (权重 30%)
    // 包含“空调”或“多媒体”的教室基础分更高
    if (room.equipment.includes('空调')) score += 15;
    if (room.equipment.includes('多媒体') || room.equipment.includes('投影')) score += 15;

    return { ...room, recommendationScore: score };
  }).sort((a, b) => b.recommendationScore - a.recommendationScore); // 按分数降序排列
};