# Tajer System

نظام محاسبي وتجاري متعدد المنصات، يستهدف تطبيقين مستقلين: Android وWindows Desktop، مع مشاركة منطق الأعمال والبيانات عبر Kotlin Multiplatform وCompose Multiplatform.

> المشروع في مرحلة التأسيس والتنفيذ. لم يصدر بعد APK أو مثبت Windows معتمد.

## المنصات
- Android: تطبيق APK عبر Android Gradle Plugin.
- Windows: تطبيق Desktop ومثبت عبر Compose Multiplatform.
- منطق مشترك في وحدة shared.
- SQLite محلي على كل جهاز، مع مزامنة Supabase عند توفر الإنترنت.

## ما تم تأسيسه
- وحدة تطبيق Compose Multiplatform تستهدف Android وJVM Desktop.
- واجهة تشغيل أولية مشتركة باللغتين العربية واتجاه واجهة قابل للتطوير.
- SQLDelight لتخزين SQLite على Android وWindows.
- نماذج مشتركة للأصناف ووحدات الأصناف.
- جداول محلية أولية للأصناف والوحدات وعمليات المزامنة الصادرة.
- GitHub Actions لبناء APK وحزمة Windows ورفعها كـ artifacts.
- قاعدة Supabase بها 29 جدولاً، وجميع جداول public مفعّل عليها RLS.

## الوحدات المستهدفة
- الأصناف والتصنيفات والوحدات المتعددة والباركود وقوائم الأسعار.
- المخازن وحركات المخزون.
- المبيعات والمشتريات والعملاء والموردون.
- الحسابات والقيود والسندات والصندوق والبنوك.
- الموظفون والأصول والتقارير والصلاحيات.

## مبادئ أساسية
1. عزل بيانات كل مؤسسة وفرع.
2. استمرار العمل دون اتصال.
3. UUID ومفاتيح idempotency لمنع تكرار عمليات المزامنة.
4. عدم تطبيق آخر كتابة تفوز على القيود والمستندات المالية.
5. المستند المرحّل لا يحذف؛ بل يعكس بقيد موثق.
6. لا تضع service_role أو مفاتيح سرية داخل تطبيق العميل.

## أوامر البناء
يتطلب JDK 17 وGradle 8.13:

```bash
gradle :shared:jvmTest
gradle :composeApp:assembleDebug
gradle :composeApp:packageDistributionForCurrentOS
```

- أمر assembleDebug ينتج APK Android.
- أمر packageDistributionForCurrentOS ينتج حزمة Windows عند تشغيله على Windows.
- ملفات CI الناجحة تُرفع كـ GitHub Actions artifacts.

## حالة التنفيذ
- [x] تأسيس المشروع متعدد المنصات.
- [x] إعداد هدف Android وWindows Desktop.
- [x] إضافة SQLite/SQLDelight وطبقة إنشاء driver لكل منصة.
- [x] إضافة جداول العملاء والموردين والمشتريات والصناديق والبنوك والحركات المالية وسجل التدقيق في Supabase.
- [x] تفعيل RLS على الجداول الجديدة والتحقق من تفعيلها على كل جداول public.
- [ ] اختبار عزل المؤسسات عملياً بمستخدمين مختلفين.
- [ ] إكمال طبقة مزامنة Outbox/Inbox واختبارات التعارض.
- [ ] استكمال قواعد الترحيل المحاسبي والمخزني.
- [ ] بناء APK ومثبت Windows والتحقق من نجاح CI.
