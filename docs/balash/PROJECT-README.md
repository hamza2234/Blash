# بلاش (Balash)

تطبيق عروض وخصومات بأسلوب الريلز، مرتّب جغرافياً حسب أقرب المحلات، مع استرداد الخصم عبر QR.

هذا المستودع يبدأ من **البنية الخلفية** (Cloudflare Worker + D1) لأنها الأساس الذي يعتمد عليه تطبيقا المستخدم والتاجر.

## البنية

```
backend/
  migrations/0001_init.sql   مخطط قاعدة بيانات D1
  src/
    app.ts                   تجميع المسارات + معالجة الأخطاء
    index.ts                 نقطة دخول Worker
    auth.ts                  الجلسات (Bearer tokens مُجزّأة) و OTP
    geo.ts                   Haversine + bounding box
    routes/
      auth.ts                تسجيل الدخول برقم الهاتف
      feed.ts                الريلز الجغرافية
      deals.ts               تفاصيل/مشاهدة/استرداد/بلاغ/مفضلة
      merchants.ts           تسجيل محل جديد
      merchant.ts            رفع العروض، الإحصائيات، مسح QR
      me.ts                  الملف الشخصي ومحفظة التوفير
      admin.ts               المراجعة، تفعيل/إيقاف المحلات، الاشتراكات
  test/                      اختبارات تكامل (node:sqlite كبديل D1)
docs/PRD-review-ar.md        مراجعة فنية للوثيقة
```

## التشغيل محلياً

```bash
cd backend
npm install
npm test          # 10 اختبارات تكامل
npm run typecheck
npm run dev       # wrangler dev (يتطلب إنشاء قاعدة D1 محلية)
```

### تهيئة Cloudflare

```bash
cd backend
npx wrangler login
npx wrangler d1 create balash            # ضع database_id في wrangler.toml
npx wrangler d1 migrations apply balash --local
npx wrangler d1 migrations apply balash --remote
npx wrangler secret put OTP_PEPPER
npx wrangler secret put ADMIN_EMAIL
npx wrangler secret put ADMIN_PASSWORD
npm run deploy
```

## واجهات الـ API

| الطريقة | المسار | الوصف |
|---|---|---|
| GET | `/api/health` | فحص الحالة |
| POST | `/api/auth/otp/request` | طلب رمز تحقق |
| POST | `/api/auth/otp/verify` | التحقق واستلام الجلسة |
| POST | `/api/auth/guest` | دخول الزائر بالجهاز (بدون OTP) |
| GET | `/api/feed?lat&lng&sort&category` | الريلز (nearby / discount) |
| GET | `/api/deals/:id` | تفاصيل عرض |
| POST | `/api/deals/:id/view` | تسجيل مشاهدة |
| POST | `/api/deals/:id/redeem` | إصدار QR (3 ساعات) |
| POST | `/api/deals/:id/report` | إبلاغ (3 بلاغات = إيقاف تلقائي) |
| POST/DELETE | `/api/deals/:id/favorite` | إضافة/إزالة من المفضلة |
| POST | `/api/merchants/register` | تسجيل محل |
| GET/POST | `/api/merchant/deals` | عرض/رفع عروض المحل |
| POST | `/api/merchant/videos/direct-upload` | رابط رفع مباشر إلى Cloudflare Stream |
| GET | `/api/merchant/stats` | إحصائيات المحل |
| POST | `/api/merchant/scan` | مسح QR (استخدام واحد) |
| GET | `/api/me`, `/api/me/savings`, `/api/me/favorites` | الملف والتوفير والمفضلة |
| POST | `/api/admin/login` | دخول الإدارة |
| GET | `/api/admin/deals` | قائمة المراجعة |
| POST | `/api/admin/deals/:id/approve\|reject` | موافقة/رفض |
| GET | `/api/admin/merchants` | المحلات |
| POST | `/api/admin/merchants/:id/activate\|suspend` | تفعيل/إيقاف |
| POST | `/api/admin/merchants/:id/subscription` | تعديل الاشتراك |
| POST | `/api/webhooks/stream` | إشعار جاهزية الفيديو من Cloudflare Stream |

## البنية المعتمدة (تطبيق + فيديو)

| الطبقة | الحل | ملاحظات |
|---|---|---|
| تطبيق الموبايل | **Amethyst fork (MIT)** | Kotlin/Compose؛ يوفّر شاشة Shorts (ريلز)، مشغل HLS، رفع وضغط الفيديو، خريطة/موقع، ماسح QR، وشريط تنقل |
| الباكند | **Cloudflare Worker + D1** | العروض، التجار، QR، الجغرافيا، المفضلة، الإشراف |
| تغذية الريلز | جسر Nostr (kind 34236) أو REST | كل عرض معتمد يُنشر كحدث فيديو قصير ليظهر في Shorts |
| Cloudflare Stream | اختياري | مسار بديل للرفع/التحويل إن لم نستخدم Blossom |

> لا نطوّر مشغلاً ولا تحميلاً مسبقاً: كل ذلك من Amethyst. مشروع VideoShorts مرفوض (بلا ترخيص).
> تفاصيل الفورك: `app/amethyst/BALASH.md` و`docs/BALASH-FORK.md`.

## قواعد العمل المطبّقة

- **حد أدنى للخصم 15%** وإلا يُرفض العرض (422).
- **3 عروض فعالة كحد أقصى** لكل محل (يشمل قيد المراجعة).
- كل عرض جديد يبدأ `PENDING` ولا يظهر قبل موافقة الإدارة.
- **3 بلاغات من مستخدمين مختلفين** تُوقف العرض تلقائياً وتزيد تحذيرات المحل.
- كود QR **يُستخدم مرة واحدة**، مرتبط بالمحل، وصلاحيته 3 ساعات.
- المحل غير المفعّل أو المنتهي اشتراكه لا تظهر عروضه.

## إعداد Cloudflare Stream

```bash
cd backend
npx wrangler secret put STREAM_ACCOUNT_ID
npx wrangler secret put STREAM_API_TOKEN
npx wrangler secret put STREAM_WEBHOOK_SECRET
# ثم ضع رمز العميل في wrangler.toml: STREAM_CUSTOMER_CODE = "abc123"
```

في لوحة Cloudflare Stream اضبط Webhook على:
`https://<your-worker>/api/webhooks/stream` مع الترويسة `x-webhook-secret`.

## الخطوات التالية

1. بناء تطبيق Flutter للريلز باستخدام `video_pool` + `media_kit`.
2. لوحة الإدارة (Cloudflare Pages).
3. تطبيق التاجر (رفع + مسح QR).

انظر `docs/PRD-review-ar.md` للتفاصيل.
