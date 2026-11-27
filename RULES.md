# 距离标注规则 (Measure Line Rules)

> 来源: `dist_draw.md` 25 个示例归纳

---

## 基本概念

```
sel = 选中元素 (绿色实线框)
hov = 悬停元素 (黄色实线框)

边缘命名:
  sel.l = 选中元素左边缘
  sel.t = 选中元素上边缘
  sel.r = 选中元素右边缘
  sel.b = 选中元素下边缘
  hov.l, hov.t, hov.r, hov.b = 同理

锚定位置 (距离线画在哪里):
  所有水平线 (左右方向) → 锚定 Y = sel.cy = (sel.t + sel.b) / 2
  所有垂直线 (上下方向) → 锚定 X = sel.cx = (sel.l + sel.r) / 2
```

---

## X 方向 (水平距离线)

| 情况 | 条件 | 画哪些线 |
|------|------|---------|
| **分离-右** | `hov.l > sel.r` | 1 条: sel.r → hov.l |
| **分离-左** | `hov.r < sel.l` | 1 条: hov.r → sel.l |
| **紧贴** | `hov.l == sel.r` 或 `hov.r == sel.l` | **不画** (距离 = 0) |
| **有交集** (交叉 / 互相包含 / 完全包含) | 除以上以外的所有情况 | `sel.l != hov.l` → 画 min→max<br>`sel.r != hov.r` → 画 min→max |

### X 方向示例

#### 分离-右 (index 1)
```
sel: (40,40)-(60,50)
hov: (70,60)-(90,70)
hov.l=70 > sel.r=60 → 分离-右

画线: sel.r(60) → hov.l(70), 距离=10
```

#### 分离-左 (index 7)
```
sel: (40,40)-(60,50)
hov: (10,60)-(30,70)
hov.r=30 < sel.l=40 → 分离-左

画线: hov.r(30) → sel.l(40), 距离=10
```

#### 紧贴 (index 2)
```
sel: (40,40)-(60,50)
hov: (60,60)-(80,70)
hov.l=60 == sel.r=60 → 紧贴

画线: 不画
```

#### 有交集-交叉 (index 3)
```
sel: (40,40)-(60,50)
hov: (50,60)-(70,70)
sel.l(40) < hov.r(70), sel.r(60) > hov.l(50) → 有交集

sel.l(40) != hov.l(50) → 画 40→50, 距离=10
sel.r(60) != hov.r(70) → 画 60→70, 距离=10
```

#### 有交集-sel包含hov (index 12, 但X方向hov更窄)
```
sel: (40,40)-(60,50)
hov: (45,60)-(55,70)

sel.l(40) != hov.l(45) → 画 40→45, 距离=5
sel.r(60) != hov.r(55) → 画 55→60, 距离=5
```

#### 有交集-hov包含sel (index 21)
```
sel: (40,40)-(60,50)
hov: (35,60)-(65,70)

sel.l(40) != hov.l(35) → 画 35→40, 距离=5
sel.r(60) != hov.r(65) → 画 60→65, 距离=5
```

#### 边缘重合-左重合 (index 20)
```
sel: (40,40)-(60,50)
hov: (40,60)-(70,70)
hov.l=40 == sel.l=40 → 左边重合

sel.l(40) == hov.l(40) → 不画左距
sel.r(60) != hov.r(70) → 画 60→70, 距离=10
```

#### 边缘重合-右重合 (index 11)
```
sel: (40,40)-(60,50)
hov: (50,60)-(60,70)
hov.r=60 == sel.r=60 → 右边重合

sel.l(40) != hov.l(50) → 画 40→50, 距离=10
sel.r(60) == hov.r(60) → 不画右距
```

---

## Y 方向 (垂直距离线) — 完全对称

| 情况 | 条件 | 画哪些线 |
|------|------|---------|
| **分离-下** | `hov.t > sel.b` | 1 条: sel.b → hov.t |
| **分离-上** | `hov.b < sel.t` | 1 条: hov.b → sel.t |
| **紧贴** | `hov.t == sel.b` 或 `hov.b == sel.t` | **不画** (距离 = 0) |
| **有交集** (交叉 / 互相包含 / 完全包含) | 除以上以外的所有情况 | `sel.t != hov.t` → 画 min→max<br>`sel.b != hov.b` → 画 min→max |

### Y 方向示例 (来自 dist_draw.md 固定 Y 场景)

#### 分离-下 (所有 25 个例子的 Y 方向都是这个情况)
```
所有例子中:
sel.t=40, sel.b=50
hov.t=60, hov.b=70

hov.t=60 > sel.b=50 → 分离-下

画线: sel.b(50) → hov.t(60), 距离=10
```

#### 分离-上 (对称场景)
```
sel: y 范围 60~70
hov: y 范围 40~50
hov.b=50 < sel.t=60 → 分离-上

画线: hov.b(50) → sel.t(60), 距离=10
```

#### 紧贴 (index 2 Y 方向)
```
sel: sel.b=50
hov: hov.t=50
hov.t == sel.b → 紧贴

画线: 不画
```

---

## 组合场景 (X × Y)

两个方向**独立判断、独立画线**，最终的距离线是 X 方向结果 + Y 方向结果的合集。

| 场景 | X 判断 | Y 判断 | 最终画的线 |
|------|--------|--------|-----------|
| 对角分离 (index 1) | 分离-右 → 1 条 | 分离-下 → 1 条 | X1 + Y1 = **2 条** |
| X 交叉 Y 分离 (index 3) | 有交集 → 2 条 | 分离-下 → 1 条 | X2 + Y1 = **3 条** |
| X 紧贴 Y 分离 (index 2) | 紧贴 → 0 条 | 分离-下 → 1 条 | **1 条** |
| 正上方 (index 4) | 有交集 (包含) → 0 条 (左右相等) | 分离-下 → 1 条 | **1 条** |
| hov 完全在 sel 内部 | 有交集 → 0~2 条 | 有交集 → 0~2 条 | **0~4 条** (取决于边缘差) |
| sel 完全在 hov 内部 | 有交集 → 2 条 | 有交集 → 2 条 | **4 条** |

---

## 伪代码

```kotlin
fun drawMeasureLines(sel, hov): Unit {

    // ====== X 方向 ======
    when {
        hov.l > sel.r ->  // 分离-右
            drawH(sel.r, hov.l, distance = hov.l - sel.r, anchorY = sel.cy)

        hov.r < sel.l ->  // 分离-左
            drawH(hov.r, sel.l, distance = sel.l - hov.r, anchorY = sel.cy)

        hov.l == sel.r || hov.r == sel.l ->  // 紧贴
            // 不画

        else -> {  // 有交集 (交叉 / 包含)
            if (sel.l != hov.l)
                drawH(min(sel.l, hov.l), max(sel.l, hov.l), |sel.l - hov.l|, sel.cy)
            if (sel.r != hov.r)
                drawH(min(sel.r, hov.r), max(sel.r, hov.r), |sel.r - hov.r|, sel.cy)
        }
    }

    // ====== Y 方向 (完全对称) ======
    when {
        hov.t > sel.b ->  // 分离-下
            drawV(sel.b, hov.t, distance = hov.t - sel.b, anchorX = sel.cx)

        hov.b < sel.t ->  // 分离-上
            drawV(hov.b, sel.t, distance = sel.t - hov.b, anchorX = sel.cx)

        hov.t == sel.b || hov.b == sel.t ->  // 紧贴
            // 不画

        else -> {  // 有交集
            if (sel.t != hov.t)
                drawV(min(sel.t, hov.t), max(sel.t, hov.t), |sel.t - hov.t|, sel.cx)
            if (sel.b != hov.b)
                drawV(min(sel.b, hov.b), max(sel.b, hov.b), |sel.b - hov.b|, sel.cx)
        }
    }
}
```
