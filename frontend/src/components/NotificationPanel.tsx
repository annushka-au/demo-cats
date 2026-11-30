import { useEffect, useRef, useState } from 'react';
import { api } from '../api';
import { getSession } from '../auth';

/**
 * Fetches fragments/notification-panel.html :: panel, pre-rendered server-side
 * (see NotificationApiController + GlobalModelAttributes), and drops it into
 * the DOM as-is - the same template the Thymeleaf pages th:replace directly,
 * so wording/layout for the right-side panel live in exactly one place.
 *
 * After that initial load, it also subscribes to GET /api/notifications/stream
 * (Server-Sent Events, pushed by PostgresFeedingListener via a Postgres LISTEN
 * on every feeding_entry insert) and patches just the affected cat in place,
 * instead of re-fetching the whole panel on every feeding.
 */
export default function NotificationPanel() {
    const [html, setHtml] = useState('');
    const containerRef = useRef<HTMLDivElement>(null);

    useEffect(() => {
        api.feedingSummaryHtml().then(setHtml).catch(() => setHtml(''));
    }, []);

    useEffect(() => {
        const token = getSession()?.token;
        if (!token) {
            return;
        }

        const source = new EventSource(`/api/notifications/stream?token=${encodeURIComponent(token)}`);
        source.addEventListener('feeding', (event) => {
            const { catName, line } = JSON.parse((event as MessageEvent).data);
            applyFeedingEvent(containerRef.current, catName, line);
        });

        return () => source.close();
    }, []);

    if (!html) {
        return null;
    }

    return <div ref={containerRef} dangerouslySetInnerHTML={{ __html: html }} />;
}

/**
 * Moves one cat out of "not fed" (first feeding only) and sets its "fed" line
 * (creating it on the first feeding, updating it in place on every later
 * feeding the same day) - `line` already carries that cat's running total for
 * today (see NotificationService.formatFedLineForToday), so a second feeding
 * updates the existing entry instead of adding a separate, stale-looking one.
 */
function applyFeedingEvent(root: HTMLElement | null, catName: string, line: string) {
    if (!root) {
        return;
    }

    const notFedList = root.querySelector('[data-section="notfed"] .notification-list');
    notFedList?.querySelectorAll('li').forEach((li) => {
        if (li.textContent?.startsWith(`${catName} `)) {
            li.remove();
        }
    });

    const fedSection = root.querySelector('[data-section="fed"]');
    if (!fedSection) {
        return;
    }

    let fedList = fedSection.querySelector('.notification-list');
    if (!fedList) {
        fedList = document.createElement('ul');
        fedList.className = 'notification-list';
        fedSection.querySelector('.notification-empty')?.remove();
        fedSection.appendChild(fedList);
    }

    const existing = Array.from(fedList.querySelectorAll('li'))
        .find((li) => li.textContent?.startsWith(`${catName} `));
    if (existing) {
        existing.textContent = line;
    } else {
        const li = document.createElement('li');
        li.textContent = line;
        fedList.appendChild(li);
    }
}
