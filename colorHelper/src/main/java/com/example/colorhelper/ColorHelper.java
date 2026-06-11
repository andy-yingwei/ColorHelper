/*
 * ============================================================
 * ColorHelper - Android 颜色处理工具类（方法总览与使用示例）
 * ============================================================
 *
 * 本类专门处理颜色值的转换、计算、Material 规范适配与安全访问。
 * 设计原则：防崩溃、保透明、合规范、易扩展。
 *
 * 【一、基础转换】
 *
 * 1. parseColor(String)
 *    功能：HEX字符串 → Color Int
 *    示例：int red = ColorHelper.parseColor("#FF5722");
 *    示例：int transparentBlue = ColorHelper.parseColor("#800000FF");
 *
 * 2. colorToHex(int)
 *    功能：Color Int → HEX字符串
 *    示例：String hex = ColorHelper.colorToHex(Color.RED); // "#FFFF0000"
 *    示例：String bgHex = ColorHelper.colorToHex(0xFF333333);
 *
 * 【二、位深转换】（硬件/压缩/传输）
 *
 * 3. rgb16ToColor(int)
 *    功能：16位色(RGB565) → 32位色(ARGB8888)
 *    示例：int color = ColorHelper.rgb16ToColor(0xF800); // 红色
 *    示例：int fromSensor = ColorHelper.rgb16ToColor(sensorData);
 *
 * 4. colorToRgb16(int)
 *    功能：32位色 → 16位色(RGB565)
 *    示例：int rgb16 = ColorHelper.colorToRgb16(Color.RED);
 *    示例：saveToDb(ColorHelper.colorToRgb16(uiColor)); // 节省存储空间
 *
 * 【三、颜色计算】
 *
 * 5. alpha(int, float)
 *    功能：调整透明度（0.0f ~ 1.0f）
 *    示例：int halfAlpha = ColorHelper.alpha(Color.RED, 0.5f);
 *    示例：int disabled = ColorHelper.alpha(themeColor, 0.38f); // Material 禁用态
 *
 * 6. darker(int, float)
 *    功能：加深颜色（保留 Alpha）
 *    示例：int darkRed = ColorHelper.darker(Color.RED, 0.2f);
 *    示例：int pressed = ColorHelper.darker(normalColor, 0.12f); // 按压态
 *
 * 7. lighter(int, float)
 *    功能：变浅颜色（保留 Alpha）
 *    示例：int lightRed = ColorHelper.lighter(Color.RED, 0.2f);
 *    示例：int hover = ColorHelper.lighter(primary, 0.08f); // 悬停态
 *
 * 8. blend(int, int, float)
 *    功能：混合两种颜色
 *    示例：int mixed = ColorHelper.blend(Color.RED, Color.BLUE, 0.5f); // 紫色
 *    示例：int overlay = ColorHelper.blend(surface, primary, 0.08f); // 水波纹
 *
 * 9. isDarkColor(int)
 *    功能：判断是否为深色（W3C 标准）
 *    示例：boolean isDark = ColorHelper.isDarkColor(backgroundColor);
 *    示例：int textColor = ColorHelper.isDarkColor(bg) ? Color.WHITE : Color.BLACK;
 *
 * 【四、Material Design 规范支持】
 *
 * 10. getThemeColor(Context, int)
 *     功能：从 Theme 获取颜色属性
 *     示例：int primary = ColorHelper.getThemeColor(this, R.attr.colorPrimary);
 *     示例：int accent = ColorHelper.getThemeColor(context, android.R.attr.colorAccent);
 *
 * 11. getColorSurface(Context)
 *     功能：获取 Material Surface 色（主题背景）
 *     示例：int surface = ColorHelper.getColorSurface(this);
 *     示例：view.setBackgroundColor(ColorHelper.getColorSurface(context));
 *
 * 12. getColorOnSurface(Context)
 *     功能：获取 Material OnSurface 色（主题文字）
 *     示例：int text = ColorHelper.getColorOnSurface(this);
 *     示例：textView.setTextColor(ColorHelper.getColorOnSurface(context));
 *
 * 13. ensureTextContrast(int, int)
 *     功能：确保文字与背景对比度达标（无障碍）
 *     示例：int safeText = ColorHelper.ensureTextContrast(Color.GRAY, backgroundColor);
 *     示例：textView.setTextColor(ColorHelper.ensureTextContrast(userColor, bgColor));
 *
 * 【五、ColorStateList 快捷创建】
 *
 * 14. createColorStateList(int, int, int)
 *     功能：快速创建常用状态颜色列表（正常/按下/禁用）
 *     示例：ColorStateList btnColors = ColorHelper.createColorStateList(
 *              normalColor, pressedColor, disabledColor);
 *     示例：button.setTextColor(ColorHelper.createColorStateList(
 *              Color.WHITE, Color.LTGRAY, Color.GRAY));
 *
 * 【六、动态取色（Android 12+）】
 *
 * 15. getDynamicThemeColor(Context, int)
 *     功能：获取动态主题颜色（Android 12+ 支持 Dynamic Colors）
 *     示例：int dynamicPrimary = ColorHelper.getDynamicThemeColor(this, R.attr.colorPrimary);
 *     示例：view.setBackgroundColor(ColorHelper.getDynamicThemeColor(context, android.R.attr.colorPrimary));
 *
 * 【七、综合使用场景】
 *
 * // 场景1：解析服务器颜色并安全显示
 * int serverColor = ColorHelper.parseColor("#FF5722");
 * view.setBackgroundColor(serverColor);
 *
 * // 场景2：按钮按压态（透明度 + 加深）
 * int normal = ColorHelper.getThemeColor(this, R.attr.colorPrimary);
 * int pressed = ColorHelper.alpha(ColorHelper.darker(normal, 0.12f), 0.9f);
 *
 * // 场景3：动态文字颜色（深色背景白字，浅色背景黑字）
 * int bg = ColorHelper.getColorSurface(context);
 * int text = ColorHelper.isDarkColor(bg) ? Color.WHITE : Color.BLACK;
 *
 * // 场景4：Material 无障碍对比度保障
 * int bgColor = ColorHelper.getThemeColor(this, R.attr.colorPrimary);
 * int textColor = ColorHelper.ensureTextContrast(Color.WHITE, bgColor);
 *
 * // 场景5：硬件颜色数据处理
 * int sensorColor16 = readFromHardware(); // RGB565
 * int displayColor = ColorHelper.rgb16ToColor(sensorColor16);
 * int compressed = ColorHelper.colorToRgb16(displayColor);
 * saveToFlash(compressed);
 *
 * // 场景6：按钮状态颜色管理
 * ColorStateList btnColors = ColorHelper.createColorStateList(
 *         ColorHelper.getThemeColor(this, R.attr.colorPrimary),
 *         ColorHelper.darker(ColorHelper.getThemeColor(this, R.attr.colorPrimary), 0.12f),
 *         ColorHelper.alpha(ColorHelper.getThemeColor(this, R.attr.colorPrimary), 0.38f)
 * );
 * button.setTextColor(btnColors);
 *
 * // 场景7：动态颜色适配（Android 12+）
 * int dynamicBg = ColorHelper.getDynamicThemeColor(this, android.R.attr.colorBackground);
 * int dynamicText = ColorHelper.getDynamicThemeColor(this, android.R.attr.textColorPrimary);
 *
 * ============================================================
 */

package com.example.colorhelper;

import android.annotation.SuppressLint;
import android.content.Context;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.content.res.TypedArray;
import android.graphics.Color;
import android.os.Build;
import android.util.Log;

import androidx.annotation.AttrRes;
import androidx.annotation.ColorInt;
import androidx.annotation.FloatRange;
import androidx.annotation.NonNull;

/**
 * 颜色工具类（不可实例化）
 * 提供颜色转换、计算、Material 规范适配与安全访问。
 */
public final class ColorHelper {

    private static final String TAG = "ColorHelper";

    // ===============================
    // 常量定义
    // ===============================
    private static final int ALPHA_MAX = 255;
    private static final int COLOR_MAX = 255;
    private static final float DARK_LUM_THRESHOLD = 0.5f;
    private static final double CONTRAST_RATIO_AA = 4.5; // WCAG AA 标准
    private static final int API_S = Build.VERSION_CODES.S; // Android 12

    private ColorHelper() {
        throw new UnsupportedOperationException("ColorHelper 工具类禁止实例化");
    }

    // ===============================
    // 一、基础转换
    // ===============================

    /**
     * 将 HEX 颜色字符串转换为 int 颜色值。
     * 支持格式：#RGB, #ARGB, #RRGGBB, #AARRGGBB
     *
     * @param hex 颜色字符串
     * @return 颜色值；解析失败返回 0（透明）
     */
    @ColorInt
    public static int parseColor(String hex) {
        if (hex == null) {
            Log.w(TAG, "parseColor: hex 为 null");
            return 0;
        }
        try {
            return Color.parseColor(hex);
        } catch (Exception e) {
            Log.e(TAG, "解析颜色错误: " + hex, e);
            return 0;
        }
    }

    /**
     * 将 int 颜色值转换为 #AARRGGBB 格式的字符串。
     *
     * @param color 颜色值
     * @return HEX 字符串
     */
    @NonNull
    public static String colorToHex(@ColorInt int color) {
        return String.format("#%08X", color);
    }

    // ===============================
    // 二、16位 / 32位 互转
    // ===============================

    /**
     * 【硬件/压缩】16位色(RGB565) 转 32位色(ARGB8888)。
     * 常用于图片压缩、底层渲染、嵌入式设备通信。
     *
     * @param rgb16 RGB565 颜色值
     * @return ARGB8888 颜色值
     */
    @ColorInt
    public static int rgb16ToColor(int rgb16) {
        if (rgb16 < 0 || rgb16 > 0xFFFF) {
            Log.w(TAG, "RGB16 值超出范围: " + rgb16);
            return 0;
        }
        int r = ((rgb16 >> 11) & 0x1F) << 3;
        int g = ((rgb16 >> 5) & 0x3F) << 2;
        int b = (rgb16 & 0x1F) << 3;
        r |= (r >> 5);
        g |= (g >> 6);
        b |= (b >> 5);
        return Color.rgb(r, g, b);
    }

    /**
     * 【硬件/压缩】32位色 转 16位色(RGB565)。
     * 注意：会丢失 Alpha 通道。
     *
     * @param color ARGB8888 颜色值
     * @return RGB565 颜色值
     */
    public static int colorToRgb16(@ColorInt int color) {
        int r = (Color.red(color) >> 3) & 0x1F;
        int g = (Color.green(color) >> 2) & 0x3F;
        int b = (Color.blue(color) >> 3) & 0x1F;
        return (r << 11) | (g << 5) | b;
    }

    // ===============================
    // 三、颜色计算
    // ===============================

    /**
     * 调整颜色透明度。
     *
     * @param color   原始颜色
     * @param percent 透明度比例 (0.0f ~ 1.0f)，0 为全透明，1 为不透明
     * @return 调整后的颜色
     */
    @ColorInt
    public static int alpha(@ColorInt int color, @FloatRange(from = 0, to = 1) float percent) {
        percent = clamp01(percent);
        int alpha = Math.round(Color.alpha(color) * percent);
        return Color.argb(
                alpha,
                Color.red(color),
                Color.green(color),
                Color.blue(color)
        );
    }

    /**
     * 加深颜色（保留 Alpha 通道）。
     *
     * @param color  原始颜色
     * @param factor 加深因子 (0.0f ~ 1.0f)，0 为不变，1 为全黑
     * @return 加深后的颜色
     */
    @ColorInt
    public static int darker(@ColorInt int color, @FloatRange(from = 0, to = 1) float factor) {
        factor = clamp01(factor);
        int alpha = Color.alpha(color);
        int r = Math.round(Color.red(color) * (1 - factor));
        int g = Math.round(Color.green(color) * (1 - factor));
        int b = Math.round(Color.blue(color) * (1 - factor));
        return Color.argb(alpha, r, g, b);
    }

    /**
     * 变浅颜色（保留 Alpha 通道）。
     *
     * @param color  原始颜色
     * @param factor 变浅因子 (0.0f ~ 1.0f)，0 为不变，1 为全白
     * @return 变浅后的颜色
     */
    @ColorInt
    public static int lighter(@ColorInt int color, @FloatRange(from = 0, to = 1) float factor) {
        factor = clamp01(factor);
        int alpha = Color.alpha(color);
        int r = Math.round(Color.red(color) + (COLOR_MAX - Color.red(color)) * factor);
        int g = Math.round(Color.green(color) + (COLOR_MAX - Color.green(color)) * factor);
        int b = Math.round(Color.blue(color) + (COLOR_MAX - Color.blue(color)) * factor);
        return Color.argb(alpha, r, g, b);
    }

    /**
     * 混合两种颜色。
     *
     * @param color1 颜色1
     * @param color2 颜色2
     * @param ratio  混合比例 (0.0f = 全是 color1, 1.0f = 全是 color2)
     * @return 混合后的颜色
     */
    @ColorInt
    public static int blend(@ColorInt int color1, @ColorInt int color2,
                            @FloatRange(from = 0, to = 1) float ratio) {
        ratio = clamp01(ratio);
        float inverse = 1f - ratio;

        int a = (int) (Color.alpha(color1) * inverse + Color.alpha(color2) * ratio);
        int r = (int) (Color.red(color1) * inverse + Color.red(color2) * ratio);
        int g = (int) (Color.green(color1) * inverse + Color.green(color2) * ratio);
        int b = (int) (Color.blue(color1) * inverse + Color.blue(color2) * ratio);

        return Color.argb(a, r, g, b);
    }

    /**
     * 判断是否为深色（W3C 亮度标准）。
     * 常用于动态设置文字颜色。
     *
     * @param color 颜色值
     * @return true 表示深色
     */
    public static boolean isDarkColor(@ColorInt int color) {
        int r = Color.red(color);
        int g = Color.green(color);
        int b = Color.blue(color);
        // W3C 相对亮度公式（整数运算，无浮点误差）
        int brightness = (299 * r + 587 * g + 114 * b) / 1000;
        return brightness < 128;
    }

    // ===============================
    // 四、Material Design 规范支持
    // ===============================

    /**
     * 从 Theme 中获取颜色属性（如 ?attr/colorPrimary）。
     *
     * @param context 上下文
     * @param attrId  Theme 属性 ID
     * @return 颜色值；获取失败返回 0
     */
    @ColorInt
    public static int getThemeColor(Context context, @AttrRes int attrId) {
        if (context == null) {
            Log.w(TAG, "getThemeColor: context 为 null");
            return 0;
        }
        try {
            TypedArray ta = context.getTheme().obtainStyledAttributes(new int[]{attrId});
            int color = ta.getColor(0, 0);
            ta.recycle();
            return color;
        } catch (Resources.NotFoundException e) {
            Log.e(TAG, "主题颜色未找到, attrId=" + attrId, e);
            return 0;
        }
    }

    /**
     * 获取 Material Surface 颜色（主题背景色）。
     */
    @ColorInt
    public static int getColorSurface(@NonNull Context context) {
        return getThemeColor(context, android.R.attr.colorBackground);
    }

    /**
     * 获取 Material OnSurface 颜色（主题文字色）。
     */
    @ColorInt
    public static int getColorOnSurface(@NonNull Context context) {
        return getThemeColor(context, android.R.attr.textColorPrimary);
    }

    /**
     * 确保文字颜色与背景色的对比度满足 WCAG AA 标准。
     *
     * @param textColor 原始文字颜色
     * @param bgColor   背景颜色
     * @return 调整后的文字颜色
     */
    @ColorInt
    public static int ensureTextContrast(@ColorInt int textColor, @ColorInt int bgColor) {
        if (contrastRatio(textColor, bgColor) >= CONTRAST_RATIO_AA) {
            return textColor;
        }
        // 自动调整为黑或白以保证可读性
        return isDarkColor(bgColor) ? Color.WHITE : Color.BLACK;
    }

    // ===============================
    // 五、ColorStateList 快捷创建
    // ===============================

    /**
     * 快速创建 ColorStateList（支持常用状态：正常/按下/禁用）。
     * 若未提供按下/禁用颜色，将自动生成默认值（按下加深12%，禁用透明度38%）。
     *
     * @param normal   正常状态颜色
     * @param pressed  按下状态颜色（可选，默认同 normal 加深12%）
     * @param disabled 禁用状态颜色（可选，默认同 normal 透明度38%）
     * @return ColorStateList 实例
     */
    @NonNull
    public static ColorStateList createColorStateList(
            @ColorInt int normal,
            @ColorInt int pressed,
            @ColorInt int disabled) {

        int pressedColor = pressed != 0 ? pressed : darker(normal, 0.12f);
        int disabledColor = disabled != 0 ? disabled : alpha(normal, 0.38f);

        int[][] states = new int[][]{
                new int[]{android.R.attr.state_pressed}, // 按下
                new int[]{android.R.attr.state_enabled, -android.R.attr.state_pressed}, // 正常（启用且未按下）
                new int[]{-android.R.attr.state_enabled} // 禁用
        };

        int[] colors = new int[]{
                pressedColor,
                normal,
                disabledColor
        };

        return new ColorStateList(states, colors);
    }

    // ===============================
    // 六、动态取色（Android 12+）
    // ===============================

    /**
     * 获取动态主题颜色（Android 12+ 支持 Dynamic Colors）。
     * 若设备不支持动态颜色，自动回退到普通主题颜色。
     *
     * @param context 上下文
     * @param attrId  Theme 属性 ID
     * @return 动态颜色值；获取失败返回 0
     */
    @SuppressLint("ResourceType")
    @ColorInt
    public static int getDynamicThemeColor(Context context, @AttrRes int attrId) {
        if (context == null) {
            Log.w(TAG, "getDynamicThemeColor: context 为 null");
            return 0;
        }

        // Android 12+ 使用动态颜色
        if (Build.VERSION.SDK_INT >= API_S) {
            try {
                return androidx.core.content.res.ResourcesCompat.getColor(
                        context.getResources(),
                        attrId,
                        context.getTheme()
                );
            } catch (Resources.NotFoundException e) {
                Log.e(TAG, "动态颜色未找到, attrId=" + attrId, e);
            }
        }

        // 回退到普通主题颜色
        return getThemeColor(context, attrId);
    }

    // ===============================
    // 私有工具方法
    // ===============================

    /** 限制浮点数在 [0,1] 区间 */
    private static float clamp01(float value) {
        return Math.max(0f, Math.min(1f, value));
    }

    /** 计算两个颜色的对比度（WCAG 标准） */
    private static double contrastRatio(@ColorInt int fg, @ColorInt int bg) {
        double lum1 = relativeLuminance(fg);
        double lum2 = relativeLuminance(bg);
        double brightest = Math.max(lum1, lum2);
        double darkest = Math.min(lum1, lum2);
        return (brightest + 0.05) / (darkest + 0.05);
    }

    /** 计算相对亮度（WCAG） */
    private static double relativeLuminance(@ColorInt int color) {
        double r = linearize(Color.red(color) / 255.0);
        double g = linearize(Color.green(color) / 255.0);
        double b = linearize(Color.blue(color) / 255.0);
        return 0.2126 * r + 0.7152 * g + 0.0722 * b;
    }

    private static double linearize(double channel) {
        return channel <= 0.03928
                ? channel / 12.92
                : Math.pow((channel + 0.055) / 1.055, 2.4);
    }
}