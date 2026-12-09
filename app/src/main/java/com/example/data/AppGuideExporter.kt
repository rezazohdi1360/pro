package com.example.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import java.io.OutputStreamWriter
import java.nio.charset.StandardCharsets

object AppGuideExporter {
    const val FILE_NAME = "FoodScience_1405_Features.txt"

    fun buildFeaturesText(): String {
        return buildString {
            appendLine("====================================================")
            appendLine("   برنامه آزمون کارشناسی ارشد صنایع غذایی - سال ۱۴۰۵")
            appendLine("====================================================")
            appendLine()
            appendLine("معرفی کلی:")
            appendLine("این برنامه به‌صورت تخصصی برای آمادگی آزمون کارشناسی ارشد علوم و مهندسی صنایع غذایی سال ۱۴۰۵ طراحی شده است و تمامی سوالات دفترچه را با پاسخ صحیح، توضیحات آموزشی و قابلیت قرائت صوتی ارائه می‌دهد.")
            appendLine()
            appendLine("امکانات کامل برنامه:")
            appendLine("۱. بانک سوالات طبقه‌بندی‌شده آزمون ۱۴۰۵:")
            appendLine("   - بخش اول: زبان عمومی و تخصصی انگلیسی (واژگان، کلوز تست و درک مطلب - ۲۵ سوال)")
            appendLine("   - بخش دوم: ریاضیات عمومی و مهندسی (سوالات ۲۶ تا ۳۶)")
            appendLine("   - بخش سوم: میکروبیولوژی مواد غذایی (سوالات ۶۵ تا ۸۰)")
            appendLine("   - بخش چهارم: تکنولوژی مواد غذایی (لبنیات، قند، روغن، غلات، کنسرو و نگهداری - سوالات ۸۱ تا ۱۱۵)")
            appendLine("   - بخش پنجم: اصول طراحی کارخانجات و مهندسی صنایع غذایی (سوالات ۱۱۶ تا ۱۳۰)")
            appendLine()
            appendLine("۲. حالت آزمون چهارگزینه‌ای و کارنامه:")
            appendLine("   - نمایش منظم: ابتدا صورت سوال، سپس ۴ گزینه و در صورت پاسخ یا درخواست، رنگی شدن گزینه صحیح (سبز) و نمایش توضیحات در زیر گزینه‌ها.")
            appendLine("   - پشتیبانی از هر دو حالت عمودی (Portrait) و افقی (Landscape) با چرخش گوشی.")
            appendLine("   - فهرست دسترسی سریع به تمام سوالات هر بخش.")
            appendLine("   - محاسبه دقیق درصد با نمره منفی (۳ به ۱) و بدون نمره منفی در کارنامه و مرور پاسخ‌ها.")
            appendLine()
            appendLine("۳. نمایش سوال و جواب درست + خواندن صوتی (اسلاید خودکار):")
            appendLine("   - دکمه «نمایش جواب درست و خواندن» برای قرائت هم‌زمان سوال و پاسخ صحیح.")
            appendLine("   - حالت اسلاید خودکار با تایمر قابل تنظیم از ۳ تا ۳۰ ثانیه.")
            appendLine("   - تنظیم سرعت خواندن صدا (۰.۶x تا ۱.۶x) و پشتیبانی دوزبانه فارسی و انگلیسی.")
            appendLine("   - امکان فعال یا غیرفعال کردن خواندن جواب درست و صبر تا پایان قرائت صوتی.")
            appendLine()
            appendLine("۴. ظاهر و تایپوگرافی:")
            appendLine("   - استفاده از فونت خوانای وزیرمتن (Vazirmatn) در کل برنامه.")
            appendLine("   - دارای تم روشن (Light)، تم تاریک (Dark) و هماهنگ با سیستم.")
            appendLine()
            appendLine("۵. فعال‌سازی برنامه و مهلت استفاده رایگان:")
            appendLine("   - برنامه به مدت ۲ روز (۴۸ ساعت) پس از اولین اجرا به‌صورت کامل و رایگان قابل استفاده است.")
            appendLine("   - پس از پایان روز دوم، تصویر کارت بانکی (شماره کارت ۶۰۳۷۹۹۷۵۶۶۰۰۷۰۳۶ به نام رضا زهدی - بانک ملی ایران) نمایش داده می‌شود.")
            appendLine("   - مبلغ فعال‌سازی دائمی برنامه: ۱۰۰ هزار تومان.")
            appendLine("   - پس از واریز، شماره رهگیری را به شماره تلفن 09156481181 ارسال کرده و کد فعال‌سازی دائمی (۲۱۱۸) را در بخش فعال‌سازی وارد نمایید.")
            appendLine()
            appendLine("۶. خروجی راهنما:")
            appendLine("   - امکان دانلود این فایل معرفی تمام امکانات برنامه با فرمت .txt از بخش تنظیمات.")
            appendLine("====================================================")
        }
    }

    fun saveToDownloads(context: Context): Result<String> {
        val content = buildFeaturesText()
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
                    put(MediaStore.Downloads.MIME_TYPE, "text/plain")
                    put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("خطا در ایجاد فایل در پوشه Downloads")
                resolver.openOutputStream(uri)?.use { stream ->
                    OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                        writer.write("\uFEFF") // UTF-8 BOM for clean Persian rendering in Windows/Android editors
                        writer.write(content)
                    }
                } ?: error("خطا در نوشتن فایل")
                "فایل $FILE_NAME در پوشه Downloads ذخیره شد."
            } else {
                error("USE_SAF")
            }
        }
    }

    fun writeToUri(context: Context, uri: Uri): Result<String> {
        val content = buildFeaturesText()
        return runCatching {
            context.contentResolver.openOutputStream(uri)?.use { stream ->
                OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                    writer.write("\uFEFF")
                    writer.write(content)
                }
            } ?: error("دسترسی به مسیر انتخاب‌شده ممکن نیست.")
            "فایل امکانات برنامه با موفقیت ذخیره شد."
        }
    }
}
