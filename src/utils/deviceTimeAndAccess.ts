import type { QuoteCategoryId, TimeOfDaySlot } from '../types/humdam';

export interface TimeSlotMeta {
  slot: TimeOfDaySlot;
  titleUr: string;
  titleEn: string;
  recommendedCategory: QuoteCategoryId;
}

export function getDeviceTimeSlot(date = new Date()): TimeSlotMeta {
  const hour = date.getHours();
  if (hour >= 5 && hour < 12) {
    return {
      slot: 'morning',
      titleUr: 'صبح کا وقت',
      titleEn: 'Morning',
      recommendedCategory: 'morning',
    };
  }
  if (hour >= 12 && hour < 17) {
    return {
      slot: 'afternoon',
      titleUr: 'دوپہر کا وقت',
      titleEn: 'Afternoon',
      recommendedCategory: 'micro-wins',
    };
  }
  if (hour >= 17 && hour < 21) {
    return {
      slot: 'evening',
      titleUr: 'شام کا وقت',
      titleEn: 'Evening',
      recommendedCategory: 'humdam-reflections',
    };
  }
  return {
    slot: 'night',
    titleUr: 'رات کا وقت',
    titleEn: 'Night',
    recommendedCategory: 'comfort',
  };
}

export function getTimeGreeting(
  preferredName: string,
  slot: TimeOfDaySlot
): { ur: string; en: string } {
  const nameUr = preferredName.trim() || 'دوست';
  const nameEn = preferredName.trim() || 'friend';
  switch (slot) {
    case 'morning':
      return {
        ur: `صبح بخیر، ${nameUr}! ایک نئی اور پُرامید صبح مبارک`,
        en: `Good morning, ${nameEn}! Wishing you a calm and hopeful morning.`,
      };
    case 'afternoon':
      return {
        ur: `دوپہر بخیر، ${nameUr}! آج کا دن کیسا گزر رہا ہے؟`,
        en: `Good afternoon, ${nameEn}! How is your day unfolding so far?`,
      };
    case 'evening':
      return {
        ur: `شام بخیر، ${nameUr}! اب تھوڑا آرام اور سکون کا وقت ہے`,
        en: `Good evening, ${nameEn}! Time to slow down and rest gently.`,
      };
    case 'night':
      return {
        ur: `شب بخیر، ${nameUr}! آج آپ نے جتنا بھی کیا، وہ کافی ہے`,
        en: `Good night, ${nameEn}! Whatever you carried today is enough.`,
      };
  }
}

export function getDayOfYear(date = new Date()): number {
  const start = new Date(date.getFullYear(), 0, 0);
  const diff = date.getTime() - start.getTime();
  const oneDay = 1000 * 60 * 60 * 24;
  return Math.max(1, Math.min(365, Math.floor(diff / oneDay)));
}

export function formatDeviceClock(date = new Date()): string {
  return date.toLocaleTimeString('en-US', {
    hour: '2-digit',
    minute: '2-digit',
    hour12: true,
  });
}

export function speakText(text: string, preferUrdu = true): void {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
    const utterance = new SpeechSynthesisUtterance(text);
    utterance.lang = preferUrdu ? 'ur-PK' : 'en-US';
    utterance.rate = 0.92;
    window.speechSynthesis.speak(utterance);
  } catch {
    // ignore speech synthesis restrictions
  }
}

export function stopSpeaking(): void {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return;
  try {
    window.speechSynthesis.cancel();
  } catch {
    // ignore
  }
}

export function vibratePulse(doublePulse = false): void {
  if (typeof navigator === 'undefined' || typeof navigator.vibrate !== 'function') return;
  try {
    navigator.vibrate(doublePulse ? [140, 110, 140] : [180]);
  } catch {
    // ignore
  }
}
