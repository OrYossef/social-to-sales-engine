# תכנית Social-to-Sales Engine – גרסה 2

2026-12-17 · היי נעים להכיר

## תקציר

Social-to-Sales Engine היא מערכת Backend ב-Java ו-Spring Boot. היא קולטת תגובות ואזכורים מ-Facebook ו-Instagram, מסווגת אותן עם סוכני AI, ומחזירה תשובה, ליד או משימה לאישור אנושי. יש לה שתי מטרות: לענות לכל מי שפונה לריזורט דרים איילנד ברשתות החברתיות, ולשמש פרויקט דגל בתיק העבודות למשרות Backend, AI Engineering ואוטומציה.

המערכת משלימה את האקוסיסטם הקיים של הריזורט: צ'אטבוט האתר (Claude API על Cloudflare Workers), מערכת ניהול ביקורות Google Business, אוטומציית WhatsApp ו-Upsell, ודשבורדי הכנסות.

### מה השתנה בגרסה 2

| שינוי | למה |
|---|---|
| נוסף שלב 0: בקשת גישה ל-Meta, שמתחיל היום | ה-webhooks של תגובות דורשים Advanced Access, Business Verification ואפליקציה במצב Live. התהליך אורך שבועות ולא תלוי בקוד |
| מענה אוטומטי נפתח בהדרגה | בהתחלה כל תגובה עוברת אישור אנושי. Auto-Reply נפתח רק לקטגוריות שהוכחו כבטוחות במדידה |
| עברית מהיום הראשון | רוב התגובות בעברית. הסיווג, ה-RAG וה-Brand Voice נבדקים בעברית כבר משלב 2 |
| סטאק מפושט | בלי Redis Streams בשלב 1. Virtual Threads וטבלת סטטוס מספיקים. Redis נשאר ל-Idempotency ול-Rate Limiting |
| גרסאות נבדקות בזמן הפיתוח | גרסאות התלויות נקבעות לפי start.spring.io ו-Maven Central בתחילת שלב 1, לא לפי המסמך |
| נוסף סט הערכה (Eval) | 80–100 תגובות מתויגות מודדות את דיוק הסיווג והניתוב. זה המספר שמבדיל את הפרויקט בראיונות |
| אסטרטגיית GitHub מוגדרת | ריפו ציבורי בחשבון האישי, בלי סודות ובלי מידע עסקי אמיתי |

## שלב 0: בקשת הגישה ל-Meta

שלב 0 מתחיל היום ורץ במקביל לפיתוח, כי בלי אישור של Meta המערכת לא תקבל תגובות אמיתיות. לפי התיעוד של Meta, כדי לקבל webhooks של comments ו-live_comments צריך שלושה דברים: Advanced Access, Business Verification, ואפליקציה במצב Live. בנוסף, החשבון שמחזיק בפוסטים חייב להיות חשבון מקצועי ציבורי.

המלכודת: App Review דורש screencast שמראה את האפליקציה משתמשת בכל הרשאה. לכן שלב 0 מתחלק לשניים. חלק א' (אדמיניסטרציה) מתחיל היום. חלק ב' (הגשה) קורה אחרי שלב 3, כשיש דשבורד אישורים להקליט.

### חלק א': הכנה (מתחילים היום)

- [ ] לוודא שחשבון האינסטגרם של הריזורט הוא חשבון מקצועי (Business) וציבורי, ומקושר לעמוד הפייסבוק.
- [ ] לוודא שיש Business Portfolio (Meta Business Suite) בבעלות הריזורט, ושאת מוגדרת בו כאדמין.
- [ ] להתחיל Business Verification לפורטפוליו של הריזורט. נדרשים מסמכי חברה, ולכן זה תלוי בבעלים או בהנהלת החשבונות.
- [ ] ליצור ב-developers.facebook.com אפליקציה מסוג Business, תחת הפורטפוליו של הריזורט ולא תחת חשבון פרטי.
- [ ] לבחור הגדרת API. ההמלצה היא Facebook Login for Business, כי היא מכסה גם תגובות בעמוד הפייסבוק וגם באינסטגרם.
- [ ] להוסיף את המוצרים Instagram, Webhooks ו-Messenger, ולהגדיר Verify Token.
- [ ] להכין את מה שאפליקציה במצב Live צריכה: כתובת למדיניות פרטיות, כתובת להוראות מחיקת נתונים, אייקון וקטגוריה. אפשר לפרסם אותם כעמודים באתר הריזורט.
- [ ] לבדוק ב-Graph API Explorer, עם Standard Access, שליפה של תגובות מפוסט אמיתי ותגובה לתגובה. כך מוודאים שההרשאות נכונות לפני שכותבים קוד.

### חלק ב': הגשה ל-App Review (אחרי שלב 3)

- [ ] לבקש רק את ההרשאות שבאמת נחוצות. לפי Meta, בקשה להרשאות מיותרות היא סיבה נפוצה לדחייה. טיוטה לבדיקה מול הדשבורד: instagram_basic, instagram_manage_comments, instagram_manage_messages (Private Reply), pages_show_list, pages_read_engagement, pages_manage_metadata, pages_manage_engagement ו-pages_messaging.
- [ ] לכל הרשאה לכתוב תיאור שימוש באנגלית, למשל: "The resort's marketing team reviews AI-drafted replies to comments on its own posts before they are published."
- [ ] להקליט screencast לכל הרשאה: כניסה עם Facebook Login, בחירת העמוד והחשבון, תגובה נכנסת, טיוטה בתור האישורים, אישור ופרסום. Meta ממליצה על ממשק באנגלית, או על כתוביות והסברים אם הממשק לא באנגלית.
- [ ] להעביר את האפליקציה למצב Live ולרשום את החשבון ל-webhooks דרך POST /{id}/subscribed_apps.

### מה עושים עד שמגיע אישור

- פרופיל dev עם MockSocialClient ו-Endpoint סימולציה. כך מפתחים ובודקים בלי Meta.
- גיבוי בשיטת Polling: עבור חשבון שבבעלותך, Meta מתעדת ש-Standard Access מספיק כדי לקרוא תגובות ולהגיב עליהן. Job מתוזמן ששולף כל כמה דקות תגובות מהפוסטים האחרונים מאפשר לעלות לאוויר בריזורט עוד לפני ה-webhooks. צריך לאמת את זה בבדיקה בחלק א'.
- שאלה פתוחה: עמוד Graph API ישן קובע שאין webhooks לתגובות על Reels, ואילו התכנית המקורית כוללת Reels. צריך לבדוק עם פוסט Reel אמיתי.

## ארכיטקטורה וזרימת נתונים

**ארכיטקטורה · מהתגובה עד המענה**

```mermaid
flowchart TD
  S["תגובות ואזכורים<br/>Facebook, Instagram"] --> W["Webhook (prod)<br/>חתימת HMAC, מענה 200 מהיר"]
  S --> PL["Polling (גיבוי)<br/>Job מתוזמן עד אישור Meta"]
  W --> I["Ingestion<br/>Idempotency: Redis ואילוץ UNIQUE ב-Postgres"]
  PL --> I
  subgraph A["סוכנים (Spring AI ו-Claude)"]
    R["Router: סיווג"] --> G["RAG: ידע בתוקף"] --> AC["Action: כלים עסקיים"]
  end
  I --> R
  AC --> PE["Policy Engine<br/>COMPLAINT, PII או ביטחון נמוך: תמיד לאישור"]
  PE -- AUTO --> AU["שליחה אוטומטית<br/>Meta Graph API עם Rate Limit"]
  PE -- APPROVAL --> AP["תור אישור<br/>דשבורד: אישור או עריכה"]
  PE -- IGNORE --> SP["SPAM<br/>שמירה ב-DB בלי מענה"]
```
_Postgres שומר כל אירוע והחלטה. Redis אחראי ל-Idempotency ול-Rate Limit._

תגובה נכנסת דרך Webhook, או דרך Polling עד שמגיע אישור Meta, עוברת שלושה סוכנים, ו-Policy Engine דטרמיניסטי מחליט לאן היא הולכת. בשלב Shadow כל תגובה שאינה SPAM הולכת לתור האישור, והמסלול האוטומטי נפתח בהדרגה.

## סטאק טכנולוגי

הסטאק נשאר Java ו-Spring, כי זה מה שמשרות Backend בישראל מחפשות. הפישוט הוא בתשתית: פחות רכיבים בשלב 1, ואותם יעדים בסוף. את מספרי הגרסאות קובעים בתחילת שלב 1 לפי start.spring.io ו-Maven Central, ולא לפי המסמך.

| שכבה | טכנולוגיה | הערות |
|---|---|---|
| שפה ו-Runtime | Java 21 ומעלה | Records ל-DTOs, Virtual Threads לעיבוד אסינכרוני |
| Framework | Spring Boot (הקו היציב העדכני) | Web, Validation, Security. JWT רק בשלב 4 |
| AI וסוכנים | Spring AI, גרסה תואמת ל-Boot | ChatClient, Structured Output, @Tool, QuestionAnswerAdvisor |
| LLM | Claude דרך Messages API | לא שולחים temperature, top_p או top_k אם גרסת ה-API הנוכחית דוחה אותם. בודקים בשלב 1 |
| Embeddings | Voyage AI | ל-Anthropic אין מודל Embeddings. בודקים איכות שליפה בעברית בשלב 2 |
| DB | PostgreSQL עם pgvector ו-Flyway | DB אחד לטבלאות ולווקטורים |
| Redis | Idempotency ו-Rate Limiting | Redis Streams נדחה. בשלב 1 העיבוד רץ על Virtual Threads עם סטטוס בטבלה |
| בדיקות | JUnit 5, Mockito, Testcontainers | ה-LLM וה-Embeddings ב-Mock בכל ריצת CI |
| הרצה | Docker Compose | פקודה אחת להרים Postgres, Redis והאפליקציה |

אם בהמשך יהיה צורך בתור אמיתי, למשל בפוסט ויראלי, מוסיפים Redis Streams בלי לשנות את ה-API. ההחלטה הזו נרשמת כ-ADR.

## אילוצי Meta ו-Instagram API

את האילוצים האלה הקוד צריך לקחת בחשבון כבר מהיום הראשון. מאמתים כל אחד מהם מול התיעוד בחלק א' של שלב 0.

| אילוץ | מה זה אומר לקוד |
|---|---|
| אימות Webhook | בקשת GET בודקת hub.verify_token ומחזירה hub.challenge. כל POST נחתם ב-X-Hub-Signature-256 עם הקידומת sha256= |
| התראות כפולות | Meta מבקשת שה-endpoint יטפל במשלוחים כפולים. התכנית המקורית מציינת שזה קורה בפוסטים ממומנים. לכן Idempotency הוא חובה |
| אין היסטוריה | Meta לא שומרת ארכיון של ההתראות, ולכן כל אירוע גולמי נשמר ב-PostgreSQL |
| חשבון ציבורי | חשבון פרטי לא מקבל התראות על תגובות או אזכורים |
| תגובות בשידור חי | התראות live_comments מגיעות רק בזמן השידור. שידור חי מייצר עומס, ולכן צריך Rate Limiting |
| Private Reply | באינסטגרם אפשר לשלוח הודעה פרטית עד 7 ימים מהתגובה. חלון שיחה של 24 שעות נפתח רק אחרי שהמשתמש עונה |
| פוסטים ממומנים | בתגובה על פוסט ממומן מגיעים גם ad_id ו-ad_title. כדאי לשמור אותם כדי למדוד לידים לפי קמפיין |
| Reels | לא ברור אם יש webhooks לתגובות על Reels. בודקים בשלב 0 |

## מודל נתונים

חמש טבלאות ב-PostgreSQL, אחת מהן וקטורית. השדות החדשים בגרסה 2 הם source, ad_id ו-prompt_version, והם מסומנים בטבלה.

| טבלה | תפקיד | שדות מפתח |
|---|---|---|
| social_events | כל תגובה או אירוע שנכנס, כמאגר היסטורי ומעקב סטטוס | id, external_event_id (UNIQUE), platform (IG/FB), source (WEBHOOK/POLLING, חדש), post_id, ad_id (חדש), author_handle, raw_text, status, created_at |
| agent_decisions | החלטות הסוכנים, ל-Audit, עלויות ו-Observability | id, event_id (FK), intent, sentiment, confidence_score, contains_pii, suggested_public_reply, suggested_dm, route (AUTO/APPROVAL/IGNORE), prompt_version (חדש), tokens_used, latency_ms, created_at |
| approval_queue | תור האישור האנושי של צוות השיווק | id, decision_id (FK), status (PENDING/APPROVED/EDITED/REJECTED), reviewed_by, final_text, reviewed_at |
| leads | לידים מתגובות עם כוונת רכישה | id, social_event_id (FK), interest_type (זוגי/ספא/יום כיף), requested_date, stage (NEW/DM_SENT/CONVERTED), created_at |
| vector_store | בסיס הידע הווקטורי (שם ברירת המחדל של Spring AI) | id, content, metadata (JSONB: category, valid_until, source), embedding |

השדה prompt_version מאפשר להשוות דיוק בין גרסאות פרומפט בסט ההערכה ובפרודקשן. מימד הווקטור נקבע לפי מודל ה-Embeddings שנבחר בשלב 2. אם מחליפים מודל, בונים את הטבלה מחדש.

## סוכנים, RAG, Tools ו-Policy Engine

שלושה סוכנים עובדים בשרשרת. אחריהם Policy Engine דטרמיניסטי מחליט אם תגובה נשלחת אוטומטית, נכנסת לתור האישור או נשמרת בלי מענה.

### Router Agent: סיווג מובנה

הסוכן מחזיר Java Record עם השדות intent (LEAD, SUPPORT, COMPLAINT, PRAISE, SPAM), sentiment, confidenceScore מ-0.0 עד 1.0, containsPii ו-extractedEntities (תאריך, סוג חבילה, מספר אורחים). הפרומפט כולל דוגמאות בעברית ובאנגלית: סלנג, שגיאות כתיב, אימוג'ים בלבד, תיוג חבר ("@דנה בואי"), ושאלות מחיר עקיפות כמו "כמה זה יוצא לזוג?".

### RAG Agent: שליפה מבוקרת

הסוכן משתמש ב-QuestionAnswerAdvisor מעל PgVectorStore עם סינון Metadata:

- רק מקטעים עם valid_until מהיום והלאה, כדי שלא יישלפו מבצעים שפגו.
- קטגוריות נפרדות: packages, faq, brand_voice ו-policies. כללי Brand Voice נשלפים תמיד.
- המקור האמיתי של הידע הוא Google Docs של הריזורט, כמו בצ'אטבוט הקיים. בריפו יש רק מסמכי דוגמה מומצאים.

### Action Agent: כלים עסקיים (@Tool)

| כלי | מה הוא עושה |
|---|---|
| checkAvailability(date, packageType) | מחזיר זמינות ומחיר משכבת ה-Service. זה המקור היחיד למחירים |
| createLead(socialEventId, interestType, requestedDate) | יוצר רשומה בטבלת leads |
| getPackageBookingLink(packageCode) | מחזיר את קישור ההזמנה הרשמי |

מגבילים את מספר קריאות ה-Tools בכל תור כדי למנוע לולאות.

### Policy Engine והפעלה הדרגתית

הכללים הקבועים:

- SPAM: סימון ב-DB בלבד, בלי מענה.
- COMPLAINT, containsPii, או ביטחון מתחת לסף: תמיד לתור האישור.
- כל השאר: לפי שלב ההפעלה בטבלה.

| שלב הפעלה | מה נשלח אוטומטית | תנאי מעבר לשלב הבא |
|---|---|---|
| A: Shadow | כלום. כל תגובה נכנסת לתור, והצוות רואה את הטיוטה | לפחות שבועיים של נתונים, ושיעור אישור ללא עריכה גבוה ב-PRAISE |
| B: תודות | PRAISE בביטחון גבוה | אין תלונות על תשובות אוטומטיות, ושיעור אישור גבוה ב-SUPPORT |
| C: שאלות פשוטות | PRAISE ו-SUPPORT בביטחון גבוה | אותו מבחן עבור LEAD |
| D: לידים | PRAISE, SUPPORT ו-LEAD בביטחון גבוה. Private Reply עם קישור הזמנה | מצב קבוע, עם בקרה שבועית |

את הסף (0.85 בתכנון הראשוני) ואת שיעור האישור הנדרש קובעים לפי נתוני סט ההערכה ושלב A. השלב הנוכחי הוא הגדרה בקונפיגורציה, כך שאפשר לחזור אחורה בלי דיפלוי.

## הקשחה ומוכנות לפרודקשן

כל סעיף כאן הוא גם נקודת שיחה בראיון. הוא מראה החלטה מודעת ולא רק קוד שעובד.

-  בודקים את external_event_id ב-Redis עם TTL. בנוסף, אילוץ UNIQUE ב-PostgreSQL מגן מפני Race Conditions.
-  קודם אימות חתימה בהשוואה בזמן קבוע (constant-time). אחר כך שמירת האירוע הגולמי, החזרת 200 OK ועיבוד אסינכרוני. יעד התכנון הוא פחות מ-50ms, ומודדים אותו בפועל.
-  מחירים וזמינות מגיעים רק מ-@Tool. מסמכי RAG מסוננים לפי תוקף.
-  גם מול Meta Graph API וגם מול צריכת הטוקנים של Claude, למשל בשידור חי או בפוסט ויראלי.
-  בפרופיל dev רצים MockSocialClient ו-Endpoint סימולציה ב-Swagger. בפרופיל prod רץ MetaGraphClient, עם Webhook או Polling לפי ההגדרה.
-  Spring Security עם JWT ותפקידים MARKETING ו-ADMIN. reviewed_by נשמר בכל החלטה.
-  שומרים tokens_used, latency_ms ו-prompt_version בכל קריאת LLM. בנוסף GlobalExceptionHandler ו-Structured Logging.
-  מפתחות נטענים ממשתני סביבה בלבד, ו-.env.example בריפו. אין PII אמיתי בבדיקות, בלוגים או ב-fixtures. ל-raw_text מגדירים מדיניות שמירה, למשל מחיקה או התממה אחרי תקופה שנקבעת עם הריזורט.

## סט הערכה (Eval)

סט הערכה של 80–100 תגובות מתויגות הוא מה שהופך את הפרויקט מדמו למערכת מדודה. הוא גם מחליט מתי מותר לפתוח Auto-Reply.

1. אוספים 80–100 תגובות אמיתיות מהעמודים של הריזורט, בפיזור על כל חמש הקטגוריות.
2. מחליפים שמות, כינויים, טלפונים וכל פרט מזהה בערכים מומצאים. משאירים כמה דוגמאות של PII מומצא כדי לבדוק את containsPii.
3. מתייגים ידנית לכל תגובה את ה-intent והמסלול הצפויים (AUTO, APPROVAL או IGNORE).
4. שומרים ב-src/test/resources/eval/comments.jsonl.
5. EvalRunner מריץ את הסט מול המודל האמיתי, ידנית ולא ב-CI, ומדפיס דוח.

המדדים בדוח:

| מדד | מה הוא מודד |
|---|---|
| דיוק סיווג | אחוז התגובות שקיבלו את ה-intent הנכון, כולל פירוק לפי קטגוריה |
| ניתוב מסוכן | מספר ה-COMPLAINT או ה-PII שנותבו ל-AUTO. היעד הוא 0 |
| מחירים מומצאים | תשובות עם מחיר שלא הגיע מ-@Tool. היעד הוא 0 |
| עלות וזמן | ממוצע טוקנים ו-latency לתגובה |

מריצים את הסט בכל שינוי פרומפט ושומרים את התוצאה לפי prompt_version. כך מקבלים היסטוריית שיפור שאפשר להציג ב-README.

## GitHub ועבודה עם Claude Code

הקוד יושב בריפו ציבורי בחשבון ה-GitHub האישי, כדי שיופיע בפרופיל שמגייסים רואים. המידע העסקי של הריזורט לא נכנס לריפו.

| מה | איפה |
|---|---|
| קוד, בדיקות, נתוני דוגמה מומצאים, README, ADRs | ריפו ציבורי social-to-sales-engine בחשבון האישי |
| מפתחות API, App Secret, Verify Token | משתני סביבה מקומיים ו-GitHub Secrets. אף פעם לא בקוד |
| מחירים, חבילות, Brand Voice | Google Docs של הריזורט, נטענים בזמן ריצה |
| קונפיגורציית פרודקשן ודיפלוי לריזורט | ריפו פרטי קטן בארגון, רק כשעולים לפרודקשן |

### הקמה

1. מתקינים GitHub CLI ומריצים gh auth login עם החשבון האישי.
2. יוצרים את הריפו: gh repo create social-to-sales-engine --public --clone
3. מוסיפים בשורש את CLAUDE.md, ואת המסמך הזה מייצאים ל-Markdown ושומרים כ-docs/PLAN.md.
4. בתוך Claude Code מריצים /install-github-app. הפקודה מתקינה את ה-Claude GitHub App, שומרת את ה-secret ופותחת PR עם קבצי ה-workflow. ממזגים את ה-PR.
5. פותחים issue לכל שלב ב-Roadmap, עם ה-Definition of Done שלו.

### שיטת העבודה

- כל שלב מתחיל במצב Plan (Shift+Tab). Claude מציע תכנית, ורק אחרי אישור הוא כותב קוד.
- כל שלב נעשה בענף phase-N-name ונגמר ב-PR. Workflow של Code Review עובר על כל PR.
- ב-issue או ב-PR אפשר לתייג @claude עם בקשה. אפשר לעבוד גם מהדפדפן או מהטלפון דרך claude.ai/code.
- כל החלטה ארכיטקטונית נרשמת כ-ADR קצר ב-docs/decisions.

פרומפט פתיחה לשלב 1:

```text
קרא את CLAUDE.md ואת docs/PLAN.md. הצע תכנית לשלב 1 בלבד: הקמת הפרויקט, docker-compose, Flyway, ו-WebhookController עם אימות חתימה ו-Idempotency. אל תכתוב קוד לפני שאאשר.
```

## Roadmap

**Roadmap · מסלול Meta לצד 4 שלבי פיתוח**

```mermaid
flowchart LR
  subgraph Meta
    M0a["שלב 0א: הכנה מול Meta<br/>אימות עסק ויצירת אפליקציה<br/>בדיקה ב-Graph API Explorer"]
    M0b["0ב: App Review<br/>screencast + Live<br/>Advanced Access"]
  end
  subgraph פיתוח
    P1["שלב 1: תשתית<br/>Webhook מאומת, Idempotency"] --> P2["שלב 2: RAG<br/>בסיס ידע, Voyage, סינון לפי תוקף"]
    P2 --> P3["שלב 3: סוכנים<br/>Router, Tools, תור אישור (HITL)"]
    P3 --> P4["שלב 4: הקשחה<br/>JWT, Rate Limit, Eval, README"]
  end
  P3 -- "דשבורד להקלטה" --> M0b
  M0b --> GL["עלייה לאוויר: שלב Shadow<br/>כל תגובה עוברת אישור, אחרי שלב 4 ואישור Meta"]
  P4 --> GL
```

שני מסלולים רצים במקביל. ההגשה ל-App Review מחכה לדשבורד של שלב 3, כי צריך להקליט אותו. העלייה לאוויר מחכה גם לשלב 4 וגם לאישור של Meta.

| שלב | משימות עיקריות | Definition of Done |
|---|---|---|
| 0א: הכנה מול Meta | Business Verification, אפליקציית Business, Webhooks, מדיניות פרטיות, בדיקה ב-Graph API Explorer | שליפת תגובות מפוסט אמיתי ותגובה לתגובה עובדות ב-Explorer |
| 1: תשתית ו-Ingestion | פרויקט Spring Boot, docker-compose עם Postgres ו-Redis, Flyway, WebhookController עם אימות חתימה, Idempotency ועיבוד אסינכרוני | Payload דמה תקין וכפול עם חתימה מחושבת מחזיר 200. רק אירוע אחד נשמר, וחתימה שגויה מחזירה 403 |
| 2: RAG ובסיס ידע | PgVectorStore עם Voyage, טעינת מסמכי דוגמה עם Metadata, Endpoint לעדכון ידע, בדיקת שליפה בעברית | שאילתות בעברית מחזירות רק חבילות בתוקף. מבצע שפג לא נשלף |
| 3: סוכנים, Tools ו-HITL | Router עם Structured Output, RAG Agent, Action Agent עם 3 כלים, Policy Engine עם שלבי הפעלה, ApprovalController ודשבורד בסיסי | 4 תגובות סימולציה (LEAD, PRAISE, COMPLAINT, SPAM) מנותבות נכון דרך Swagger, עם רשומה תואמת ב-leads או ב-approval_queue |
| 0ב: App Review | screencast לכל הרשאה, תיאורי שימוש, הגשה, מעבר ל-Live, רישום ל-subscribed_apps | האפליקציה ב-Live ו-webhook אמיתי מגיע מתגובה על פוסט של הריזורט |
| 4: הקשחה ותיעוד | JWT, Rate Limiting, בדיקות יחידה ו-Testcontainers, סט Eval ו-EvalRunner, README עם Mermaid ו-ADRs | ./mvnw verify ירוק ו-docker compose up עובד. דוח Eval מתפרסם ב-README |
| עלייה לאוויר | פרופיל prod מול Meta (Webhook, או Polling אם האישור מתעכב) במצב Shadow | שבועיים של נתונים אמיתיים, ואז החלטה על מעבר לשלב B |

## הצגה בקורות חיים ובראיונות

מה שמבדיל את הפרויקט הוא שלושה דברים: הוא רץ בעסק אמיתי, הוא מדוד בסט הערכה, וכל החלטה בו מתועדת.

### מה חייב להופיע ב-README

- דיאגרמת Mermaid של המסלול מה-Webhook ועד תור האישור.
- טבלת תוצאות Eval: דיוק סיווג, ניתוב מסוכן, מחירים מומצאים, עלות לתגובה.
- קישורים ל-ADRs: למה pgvector במקום DB וקטורי נפרד, למה Voyage AI, למה Idempotency דו-שכבתי, למה Tools דטרמיניסטיים למחירים, ולמה הפעלה הדרגתית של Auto-Reply.
- הפעלה בפקודה אחת, docker compose up, וסימולציה ב-Swagger בלי חשבון Meta.
- הקלטת דמו קצרה. אפשר להשתמש ב-screencast שהוכן ל-App Review.

### נוסח לקורות החיים (ממלאים את המספרים אחרי המדידה)

 — AI Multi-Agent Social Automation (Spring Boot, Spring AI, Claude, PostgreSQL/pgvector, Redis, Docker)

- Built an event-driven Java backend that ingests Facebook/Instagram comments via signed webhooks, with two-layer idempotency, rate limiting and async processing.
- Designed a multi-agent workflow (router, RAG with metadata filtering, tool-calling action agent) that turns comments into leads and routes complaints and low-confidence replies to a JWT-secured approval queue.
- Measured on a [N]-comment Hebrew/English eval set: [X]% intent accuracy, 0 complaints auto-sent, 0 invented prices.
- In production at Dream Island Resort: [N] comments handled, [N] leads created, median response time [X] min.

שורה שלא מומשה עדיין לא נכנסת לקורות החיים.

## מקורות

- 
- 
- 
- 
- 
- 
- 
- 

