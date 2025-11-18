package com.musicxml.ar.glasses

/**
 * 乐谱数据源配置
 * 
 * 切换数据源只需修改这里的配置：
 * 1. USE_CLOUD = false: 使用本地 assets（默认，无需网络）
 * 2. USE_CLOUD = true: 使用云端下载（需要配置 CLOUD_BASE_URL）
 * 
 * 云端 URL 示例：
 * - 阿里云 OSS: "https://your-bucket.oss-cn-hangzhou.aliyuncs.com/scores"
 * - 腾讯云 COS: "https://your-bucket-1234567890.cos.ap-guangzhou.myqcloud.com/scores"
 * - GitHub: "https://raw.githubusercontent.com/user/repo/main/scores"
 * - Gitee: "https://gitee.com/user/repo/raw/master/scores"
 */
object ScoreConfig {
    /**
     * 是否使用云端下载
     * false = 使用本地 assets（默认）
     * true = 使用云端 URL
     */
    const val USE_CLOUD = true
    
    /**
     * 云端基础 URL（当 USE_CLOUD = true 时生效）
     * 注意：URL 末尾不要加斜杠
     */
    const val CLOUD_BASE_URL = "https://musicxml-ar-scores.oss-cn-hangzhou.aliyuncs.com/scores"
    
    /**
     * 是否启用智能降级
     * true = 云端失败时自动使用本地 assets
     * false = 云端失败直接报错
     */
    const val ENABLE_FALLBACK = true
    
    /**
     * 网络请求超时时间（毫秒）
     */
    const val NETWORK_TIMEOUT_MS = 10000L
}
