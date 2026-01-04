package com.nbsoftware.learningplan.util

import androidx.room.TypeConverter

/**
 * [ColorListConverter] 是一个 Room 类型转换器，用于在 Room 数据库中存储和读取 [List]<[Int]> 类型的数据。
 *
 * 由于 Room 不直接支持存储复杂对象（如列表），此转换器提供了两种方法：
 * - [fromColorList] 将 [List]<[Int]> 转换为逗号分隔的 [String] 字符串，以便 Room 存储。
 * - [toColorList] 将存储在数据库中的逗号分隔 [String] 字符串转换回 [List]<[Int]>。
 */
class ColorListConverter {

    @TypeConverter
    fun fromColorList(colorList: List<Int>): String {
        return colorList.joinToString(",") { it.toString() }
    }

    @TypeConverter
    fun toColorList(colorListString: String): List<Int> {
        return colorListString.split(",").map { it.toInt() }
    }
}