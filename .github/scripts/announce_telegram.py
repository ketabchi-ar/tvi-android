#!/usr/bin/env python3
"""Post bilingual (FA/EN) update announcements from GitHub to Telegram."""
import html
import json
import os
import re
import sys
import urllib.parse
import urllib.request


PREFIX_LABELS = {
    "feat": ("✨ ویژگی جدید", "✨ New"),
    "fix": ("🛠 رفع مشکل", "🛠 Fix"),
    "perf": ("⚡ بهبود سرعت", "⚡ Performance"),
    "refactor": ("♻️ بهینه‌سازی", "♻️ Improvement"),
    "style": ("🎨 ظاهر و رابط کاربری", "🎨 UI/UX"),
    "docs": ("📝 مستندات", "📝 Docs"),
    "ci": ("⚙️ زیرساخت و انتشار", "⚙️ CI/CD"),
    "chore": ("🔧 نگهداری", "🔧 Maintenance"),
}

_CONV_RE = re.compile(r"^([a-zA-Z]+)(?:\(([^)]+)\))?:\s*(.+)$")
_ADMIN_SCOPE_RE = re.compile(r"\badmin\b", re.IGNORECASE)


def translate_to_persian(text: str) -> str:
    """Translate English update description to natural Persian."""
    clean = (text or "").strip()
    if not clean:
        return clean
    try:
        url = (
            "https://translate.googleapis.com/translate_a/single"
            f"?client=gtx&sl=en&tl=fa&dt=t&q={urllib.parse.quote(clean)}"
        )
        req = urllib.request.Request(url, headers={"User-Agent": "TVI-Announcer/1.0"})
        with urllib.request.urlopen(req, timeout=8) as resp:
            data = json.loads(resp.read().decode("utf-8"))
        translated = "".join(seg[0] for seg in (data[0] or []) if seg and seg[0])
        return translated.strip() or clean
    except Exception:
        return clean


def is_admin_only_commit(subject: str) -> bool:
    s = subject.strip()
    if "[skip announce]" in s.lower() or "[admin]" in s.lower():
        return True
    m = _CONV_RE.match(s)
    if m and m.group(2) and _ADMIN_SCOPE_RE.search(m.group(2)):
        return True
    if "admin.html" in s.lower() or "admin panel" in s.lower():
        return True
    return False


def format_commit_line(subject: str) -> tuple[str, str]:
    s = subject.strip()
    m = _CONV_RE.match(s)
    if m:
        kind = m.group(1).lower()
        scope = m.group(2)
        raw_desc = m.group(3).strip()
        desc_en = html.escape(raw_desc)
        desc_fa = html.escape(translate_to_persian(raw_desc))
        fa_lbl, en_lbl = PREFIX_LABELS.get(kind, ("📌 بروزرسانی", "📌 Update"))
        scope_txt = f" [{html.escape(scope)}]" if scope else ""
        return (
            f"• <b>{fa_lbl}{scope_txt}:</b> {desc_fa}",
            f"• <b>{en_lbl}{scope_txt}:</b> {desc_en}",
        )
    escaped_en = html.escape(s)
    escaped_fa = html.escape(translate_to_persian(s))
    return f"• {escaped_fa}", f"• {escaped_en}"


def build_message() -> str:
    event_name = os.getenv("GITHUB_EVENT_NAME", "push")
    repo = os.getenv("GITHUB_REPOSITORY", "ketabchi-ar/tvi-platform")
    event_path = os.getenv("GITHUB_EVENT_PATH", "")
    custom_note = os.getenv("CUSTOM_NOTE", "").strip()
    app_label = os.getenv("ANNOUNCE_APP_LABEL", "TVI.ir")
    site_url = os.getenv("ANNOUNCE_SITE_URL", "https://tvi.ir")
    site_cta_fa = os.getenv("ANNOUNCE_CTA_FA", "ورود به سایت TVI.ir")

    event = {}
    if event_path and os.path.exists(event_path):
        with open(event_path, "r", encoding="utf-8") as f:
            event = json.load(f)

    fa_items = []
    en_items = []
    title_en = "Platform Update"
    title_fa = "بروزرسانی جدید"
    link_url = f"https://github.com/{repo}"

    if custom_note:
        fa_items.append(f"• {html.escape(translate_to_persian(custom_note))}")
        en_items.append(f"• {html.escape(custom_note)}")
    elif event_name == "release":
        rel = event.get("release", {})
        tag = html.escape(rel.get("tag_name") or "Release")
        title_fa = f"انتشار نسخه {tag}"
        title_en = f"Release {tag}"
        link_url = rel.get("html_url") or link_url
        body = (rel.get("body") or "").strip()
        for line in body.splitlines():
            clean = line.strip().lstrip("-*• ").strip()
            if clean and not is_admin_only_commit(clean):
                fa_l, en_l = format_commit_line(clean)
                fa_items.append(fa_l)
                en_items.append(en_l)
    else:
        import subprocess
        count_out = subprocess.check_output(["git", "rev-list", "--count", "HEAD"], text=True).strip()
        commit_count = int(count_out) if count_out.isdigit() else 0
        batch_every = int(os.getenv("ANNOUNCE_BATCH_EVERY", "3"))
        if batch_every > 1 and commit_count % batch_every != 0:
            print(f"Commit #{commit_count}; waiting for every {batch_every}rd commit to batch announce.")
            sys.exit(0)

        log_out = subprocess.check_output(
            ["git", "log", f"-n{batch_every}", "--pretty=format:%s"], text=True
        )
        subjects = [line.strip() for line in log_out.splitlines() if line.strip()]
        for msg in subjects:
            if is_admin_only_commit(msg):
                continue
            fa_l, en_l = format_commit_line(msg)
            fa_items.append(fa_l)
            en_items.append(en_l)

        # Include latest commits from companion repo (combine Android + Web)
        companion_repo = os.getenv("COMPANION_REPO", "").strip()
        if companion_repo:
            try:
                api_url = f"https://api.github.com/repos/{companion_repo}/commits?per_page=3"
                creq = urllib.request.Request(api_url, headers={"User-Agent": "TVI-Announcer/1.0"})
                with urllib.request.urlopen(creq, timeout=6) as cresp:
                    cdata = json.loads(cresp.read().decode("utf-8"))
                comp_fa, comp_en = [], []
                for item in (cdata or []):
                    cmsg = ((item.get("commit") or {}).get("message") or "").splitlines()[0].strip()
                    if not cmsg or is_admin_only_commit(cmsg):
                        continue
                    fa_l, en_l = format_commit_line(cmsg)
                    comp_fa.append(fa_l)
                    comp_en.append(en_l)
                if comp_fa:
                    comp_label = os.getenv("COMPANION_LABEL", companion_repo)
                    fa_items.append(f"\n🌐 <b>{html.escape(comp_label)}:</b>")
                    fa_items.extend(comp_fa)
                    en_items.append(f"\n🌐 <b>{html.escape(comp_label)}:</b>")
                    en_items.extend(comp_en)
            except Exception:
                pass

    if not fa_items:
        print("No public announceable changes found; skipping.")
        sys.exit(0)

    fa_block = "\n".join(fa_items)
    en_block = "\n".join(en_items)

    return (
        f"🎬 <b>{html.escape(app_label)} — {title_fa}</b>\n\n"
        f"{fa_block}\n\n"
        f"🌐 <a href=\"{html.escape(site_url)}\">{html.escape(site_cta_fa)}</a>\n"
        f"━━━━━━━━━━━━━━\n"
        f"🎬 <b>{html.escape(app_label)} — {title_en}</b>\n\n"
        f"{en_block}\n\n"
        f"🔗 <a href=\"{html.escape(link_url)}\">View Changes on GitHub</a>"
    )


def send_telegram(text: str) -> None:
    token = os.environ["TELEGRAM_BOT_TOKEN"].strip()
    chat_id = os.environ["TELEGRAM_CHANNEL_ID"].strip()
    url = f"https://api.telegram.org/bot{token}/sendMessage"
    payload = json.dumps({
        "chat_id": chat_id,
        "text": text,
        "parse_mode": "HTML",
        "disable_web_page_preview": True,
    }).encode("utf-8")
    req = urllib.request.Request(
        url,
        data=payload,
        headers={"Content-Type": "application/json"},
        method="POST",
    )
    with urllib.request.urlopen(req, timeout=15) as resp:
        res = json.loads(resp.read().decode("utf-8"))
        if not res.get("ok"):
            raise RuntimeError(f"Telegram API error: {res}")
        print("Telegram announcement sent:", res["result"]["message_id"])


if __name__ == "__main__":
    message = build_message()
    send_telegram(message)
