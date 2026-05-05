const axios = require('axios');

// API基础URL
const BASE_URL = 'http://localhost:8080/api';
let token = '';

// 登录获取token
async function login() {
  try {
    const response = await axios.post(`${BASE_URL}/auth/login`, {
      username: 'admin',
      password: '123456'
    });
    if (response.data.code === 200) {
      token = response.data.data.token;
      console.log('登录成功');
      return true;
    } else {
      console.error('登录失败:', response.data.message);
      return false;
    }
  } catch (error) {
    console.error('登录失败:', error.message);
    return false;
  }
}

// 生成随机时间
function generateRandomTime() {
  const hours = Math.floor(Math.random() * 10) + 8; // 8-17点
  const minutes = Math.floor(Math.random() * 60);
  return `${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:00`;
}

// 生成随机日期（未来30天内）
function generateRandomDate() {
  const today = new Date();
  const randomDays = Math.floor(Math.random() * 30);
  const randomDate = new Date(today);
  randomDate.setDate(today.getDate() + randomDays);
  return randomDate.toISOString().split('T')[0];
}

// 生成排课数据
async function generateSchedules() {
  // 先登录
  const loginSuccess = await login();
  if (!loginSuccess) {
    return;
  }
  
  // 创建axios实例，携带token
  const axiosInstance = axios.create({
    headers: {
      'Authorization': `Bearer ${token}`
    }
  });
  
  try {
    // 获取所有课程
    const coursesResponse = await axiosInstance.get(`${BASE_URL}/course/all`);
    const courses = coursesResponse.data.data || [];
    
    if (courses.length === 0) {
      console.error('没有课程数据');
      return;
    }
    
    // 获取所有教练
    const coachesResponse = await axiosInstance.get(`${BASE_URL}/coach/all`);
    const coaches = coachesResponse.data.data || [];
    
    if (coaches.length === 0) {
      console.error('没有教练数据');
      return;
    }
    
    // 场馆列表
    const venues = ['主馆', '副馆', '瑜伽馆', '力量区', '有氧区'];
    
    // 生成20条排课数据
    for (let i = 0; i < 20; i++) {
      const randomCourse = courses[Math.floor(Math.random() * courses.length)];
      const randomCoach = coaches[Math.floor(Math.random() * coaches.length)];
      const scheduleDate = generateRandomDate();
      const startTime = generateRandomTime();
      
      // 计算结束时间（课程时长1-2小时）
      const startHour = parseInt(startTime.split(':')[0]);
      const duration = Math.floor(Math.random() * 2) + 1;
      const endHour = startHour + duration;
      const endTime = `${endHour.toString().padStart(2, '0')}:${startTime.split(':')[1]}:00`;
      
      const scheduleData = {
        courseId: randomCourse.id,
        coachId: randomCoach.id,
        scheduleDate: scheduleDate,
        startTime: startTime,
        endTime: endTime,
        venue: venues[Math.floor(Math.random() * venues.length)],
        maxPeople: Math.floor(Math.random() * 20) + 5, // 5-24人
        currentPeople: 0,
        status: 1 // 正常状态
      };
      
      try {
        const response = await axiosInstance.post(`${BASE_URL}/schedule`, scheduleData);
        console.log(`成功添加排课 ${i + 1}: ${randomCourse.name} - ${randomCoach.name}`);
      } catch (error) {
        console.error(`添加排课 ${i + 1} 失败:`, error.response?.data || error.message);
      }
      
      // 延迟一下，避免请求过于频繁
      await new Promise(resolve => setTimeout(resolve, 100));
    }
    
    console.log('排课数据生成完成');
  } catch (error) {
    console.error('生成排课数据失败:', error.message);
  }
}

// 执行生成排课数据
generateSchedules();
