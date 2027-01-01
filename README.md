# Meteor666 1.12.2 Forge 移植

Meteor Client 1.21.4 魔改版自定义模块的 1.12.2 Forge 重写工程。

## 模块

- `666`（SixSixSix）：找最近玩家，贴到其身后，每 tick 最多 18 格，4 段发包，带 anti-kick
- `PacketSpam`：每 tick 连发 100 个随机偏移位置包
- `FlightSpeedBypass`：飞行加速 + 位移超过 9.0 格时拆包（≤10 包）

## 构建（需要 JDK 8 + Gradle 4.x）

```
gradle build
# 产物 build/libs/meteorlegacy-1.12.2-1.0.0.jar -> .minecraft/mods
```

Forge 1.12.2-14.23.5.2859，客户端。
