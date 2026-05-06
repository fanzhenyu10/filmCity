<template>
  <div class="login-container">
    <!-- 动态粒子背景 -->
    <div class="particles-bg"></div>
    <!-- 炫光登录框 -->
    <div class="login-card">
      <div class="neon-border"></div>
      <div class="card-header">
        <h1 class="title-glow">✨ 电影购票系统 ✨</h1>
        <div class="subtitle">登录您的魔幻影城</div>
      </div>
      <el-form ref="formRef" :model="data.form" :rules="data.rules" class="luxury-form">
        <el-form-item prop="username">
          <el-input :prefix-icon="User" size="large" v-model="data.form.username" placeholder="账号"class="luxury-input"></el-input>
        </el-form-item>
        <el-form-item prop="password">
          <el-input show-password :prefix-icon="Lock" size="large" v-model="data.form.password" placeholder="密码" class="luxury-input" ></el-input>
        </el-form-item>
        <el-form-item prop="role">
          <el-select size="large" v-model="data.form.role" placeholder="选择身份" class="luxury-select">
            <el-option value="ADMIN" label="👑 管理员"></el-option>
            <el-option value="CINEMA" label="🏢 电影院"></el-option>
            <el-option value="USER" label="🎬 普通用户"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button size="large" class="login-glow-btn" @click="login"> 登 录 🚀 </el-button>
        </el-form-item>
        <div class="register-link">
          还没有账号？ <a href="/register">点击注册 →</a>
        </div>
      </el-form>

      <!-- 装饰性光球 -->
      <div class="floating-orb orb1"></div>
      <div class="floating-orb orb2"></div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref, onMounted } from "vue";
import { User, Lock } from "@element-plus/icons-vue";
import request from "@/utils/request.js";
import { ElMessage } from "element-plus";

const data = reactive({
  form: {},
  rules: {
    username: [{ required: true, message: "请输入账号", trigger: "blur" }],
    password: [{ required: true, message: "请输入密码", trigger: "blur" }],
    role: [{ required: true, message: "请选择角色", trigger: "blur" }],
  },
});
const formRef = ref();

const login = () => {
  formRef.value.validate((valid) => {
    if (valid) {
      request.post("/login", data.form).then((res) => {
        if (res.code === "200") {
          ElMessage.success("登录成功，准备穿梭...");
          localStorage.setItem("xm-user", JSON.stringify(res.data));
          setTimeout(() => {
            if (res.data.role === "USER") location.href = "/front";
            else location.href = "/manager/home";
          }, 500);
        } else {
          ElMessage.error(res.msg);
        }
      });
    }
  });
};

// 动态生成粒子背景（简单 canvas 粒子）
onMounted(() => {
  const canvas = document.createElement("canvas");
  const container = document.querySelector(".particles-bg");
  if (!container) return;
  canvas.style.position = "absolute";
  canvas.style.top = "0";
  canvas.style.left = "0";
  canvas.style.width = "100%";
  canvas.style.height = "100%";
  canvas.style.pointerEvents = "none";
  container.appendChild(canvas);
  const ctx = canvas.getContext("2d");
  let width, height;
  let particles = [];

  const resize = () => {
    width = window.innerWidth;
    height = window.innerHeight;
    canvas.width = width;
    canvas.height = height;
  };
  window.addEventListener("resize", resize);
  resize();

  class Particle {
    constructor() {
      this.x = Math.random() * width;
      this.y = Math.random() * height;
      this.size = Math.random() * 3 + 1;
      this.speedX = (Math.random() - 0.5) * 1.2;
      this.speedY = (Math.random() - 0.5) * 0.8;
      this.color = `hsla(${Math.random() * 360}, 80%, 60%, 0.6)`;
    }
    update() {
      this.x += this.speedX;
      this.y += this.speedY;
      if (this.x < 0) this.x = width;
      if (this.x > width) this.x = 0;
      if (this.y < 0) this.y = height;
      if (this.y > height) this.y = 0;
    }
    draw() {
      ctx.beginPath();
      ctx.arc(this.x, this.y, this.size, 0, Math.PI * 2);
      ctx.fillStyle = this.color;
      ctx.fill();
    }
  }

  for (let i = 0; i < 120; i++) {
    particles.push(new Particle());
  }

  function animate() {
    ctx.clearRect(0, 0, width, height);
    for (let p of particles) {
      p.update();
      p.draw();
    }
    requestAnimationFrame(animate);
  }
  animate();
});
</script>

<style scoped>
/* ========== 花里胡哨的全局样式 ========== */
.login-container {
  height: 100vh;
  width: 100%;
  overflow: hidden;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  background: radial-gradient(circle at 20% 30%, #0a0f2a, #030617);
}

/* 粒子背景层 */
.particles-bg {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 0;
}

/* ===== 核心登录卡片 ===== 花里胡哨max */
.login-card {
  width: 500px;
  background: rgba(8, 12, 30, 0.65);
  backdrop-filter: blur(16px);
  border-radius: 48px;
  padding: 40px 45px 50px;
  position: relative;
  z-index: 20;
  border: 1px solid rgba(255, 255, 255, 0.25);
  box-shadow: 0 25px 50px -12px rgba(0, 0, 0, 0.8), 0 0 0 2px rgba(255, 0, 255, 0.2) inset,
    0 0 30px rgba(255, 0, 200, 0.3);
  animation: flipFloat 0.9s ease-out;
  transition: transform 0.3s, box-shadow 0.3s;
}

.login-card:hover {
  transform: translateY(-8px) scale(1.01);
  box-shadow: 0 30px 60px -12px black, 0 0 0 3px rgba(0, 255, 255, 0.4) inset,
    0 0 45px rgba(0, 255, 200, 0.5);
}

.neon-border {
  position: absolute;
  inset: 0;
  border-radius: 48px;
  padding: 3px;
  background: linear-gradient(135deg, #ff00cc, #3333ff, #00ffcc);
  mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask: linear-gradient(#fff 0 0) content-box, linear-gradient(#fff 0 0);
  -webkit-mask-composite: xor;
  mask-composite: exclude;
  pointer-events: none;
  opacity: 0.7;
  animation: rotateBorder 8s linear infinite;
}

@keyframes rotateBorder {
  0% {
    background: linear-gradient(135deg, #ff00cc, #3333ff, #00ffcc);
  }
  50% {
    background: linear-gradient(225deg, #ffaa00, #ff33cc, #33ffcc);
  }
  100% {
    background: linear-gradient(315deg, #ff00cc, #3333ff, #00ffcc);
  }
}

@keyframes flipFloat {
  0% {
    opacity: 0;
    transform: perspective(800px) rotateY(60deg) translateX(150px);
  }
  60% {
    opacity: 1;
    transform: perspective(800px) rotateY(-10deg) translateX(0);
  }
  100% {
    transform: perspective(800px) rotateY(0deg);
  }
}

.title-glow {
  font-size: 28px;
  text-align: center;
  margin-bottom: 8px;
  font-weight: 800;
  background: linear-gradient(135deg, #ffe6f0, #ffb3ff, #80ffff);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
  letter-spacing: 2px;
  filter: drop-shadow(0 0 12px #ff66cc);
}

.subtitle {
  text-align: center;
  color: #ccccee;
  margin-bottom: 32px;
  font-size: 14px;
  letter-spacing: 2px;
}

/* 超炫输入框 */
.luxury-input :deep(.el-input__wrapper) {
  background: rgba(15, 20, 45, 0.8);
  border-radius: 36px;
  box-shadow: 0 0 0 1px rgba(0, 255, 255, 0.3), 0 2px 12px rgba(0, 0, 0, 0.3);
  transition: all 0.3s;
}
.luxury-input :deep(.el-input__wrapper:hover) {
  box-shadow: 0 0 0 2px #ff66cc, 0 0 18px #ff33aa;
  background: rgba(10, 12, 35, 0.9);
}
.luxury-input :deep(.el-input__inner) {
  color: #fff5f5;
  font-weight: 500;
}
.luxury-input :deep(.el-input__prefix) {
  color: #ff66cc;
  margin-left: 12px;
}

/* 选择框华丽变身 */
.luxury-select {
  width: 100%;
}
.luxury-select :deep(.el-input__wrapper) {
  background: rgba(15, 20, 45, 0.8);
  border-radius: 36px;
  box-shadow: 0 0 0 1px #33ccff;
}
.luxury-select :deep(.el-select__caret) {
  color: #ff44aa;
}
.luxury-select :deep(.el-input__inner) {
  color: #ffeef2;
}

/* 登录按钮 · 赛博朋克风格 */
.login-glow-btn {
  width: 100%;
  padding: 16px;
  background: linear-gradient(95deg, #ff00aa, #7700ff);
  border: none;
  border-radius: 60px;
  color: white;
  font-size: 18px;
  font-weight: bold;
  letter-spacing: 4px;
  cursor: pointer;
  transition: 0.2s;
  box-shadow: 0 5px 20px rgba(255, 0, 170, 0.5), 0 0 12px #ff33ff inset;
  animation: btnPulse 1.8s infinite;
}

.login-glow-btn:hover {
  transform: scale(1.02);
  background: linear-gradient(95deg, #ff33bb, #9900ff);
  box-shadow: 0 0 30px #ff77ff, 0 5px 25px #ff00aa;
  letter-spacing: 6px;
}

@keyframes btnPulse {
  0% {
    box-shadow: 0 0 5px #ff33ff, 0 5px 15px rgba(255, 0, 170, 0.5);
  }
  50% {
    box-shadow: 0 0 20px #ff66ff, 0 5px 25px #ff33cc;
  }
  100% {
    box-shadow: 0 0 5px #ff33ff, 0 5px 15px rgba(255, 0, 170, 0.5);
  }
}

.register-link {
  text-align: right;
  margin-top: 20px;
  color: #b0b0ff;
  font-weight: 500;
}
.register-link a {
  color: #ff88dd;
  text-decoration: none;
  font-weight: bold;
  transition: 0.2s;
}
.register-link a:hover {
  text-shadow: 0 0 8px #ff66ff;
  color: #ffccff;
}

/* 装饰小球体 */
.floating-orb {
  position: absolute;
  width: 80px;
  height: 80px;
  border-radius: 50%;
  background: radial-gradient(circle, #ff66aa, #ff22aa);
  filter: blur(32px);
  opacity: 0.4;
  z-index: -1;
  animation: orbMove 10s infinite alternate;
}
.orb1 {
  top: 15%;
  left: 8%;
  width: 120px;
  height: 120px;
  background: radial-gradient(circle, #33aaff, #2266ff);
}
.orb2 {
  bottom: 10%;
  right: 15%;
  width: 150px;
  height: 150px;
  background: radial-gradient(circle, #cc33ff, #7700aa);
  animation-duration: 14s;
}
@keyframes orbMove {
  0% {
    transform: translate(0, 0) scale(1);
  }
  100% {
    transform: translate(40px, 30px) scale(1.3);
  }
}

/* 响应式微调 */
@media (max-width: 650px) {
  .login-card {
    width: 90%;
    padding: 30px 25px;
  }
}
</style>