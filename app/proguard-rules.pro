# 默认规则 + R8 开启（v2.1.1 起启用混淆压缩）
# lunar-java 为纯查表实现，keep 全库防止任何间接访问被裁剪（体积代价可忽略，库仅 200KB 级）
-keep class com.nlf.calendar.** { *; }
