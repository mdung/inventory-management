import { describe, it, expect } from 'vitest'
import {
  formatCurrency,
  formatDate,
  formatDateTime,
  formatRelativeTime,
  generateId,
  capitalize,
  toTitleCase,
  truncate,
  isValidEmail,
  isValidPhone,
  formatPhone,
  getInitials,
  sleep,
  deepClone,
} from '../utils'

describe('Utility Functions', () => {
  describe('formatCurrency', () => {
    it('should format currency correctly', () => {
      expect(formatCurrency(1234.56)).toBe('$1,234.56')
      expect(formatCurrency(0)).toBe('$0.00')
      expect(formatCurrency(-100)).toBe('-$100.00')
    })

    it('should handle different currencies', () => {
      expect(formatCurrency(1234.56, 'EUR')).toBe('€1,234.56')
      expect(formatCurrency(1234.56, 'GBP')).toBe('£1,234.56')
    })
  })

  describe('formatDate', () => {
    it('should format date correctly', () => {
      const date = new Date('2024-01-15')
      expect(formatDate(date)).toBe('Jan 15, 2024')
    })

    it('should handle string dates', () => {
      expect(formatDate('2024-01-15')).toBe('Jan 15, 2024')
    })
  })

  describe('formatDateTime', () => {
    it('should format date and time correctly', () => {
      const date = new Date('2024-01-15T14:30:00')
      const formatted = formatDateTime(date)
      expect(formatted).toMatch(/Jan 15, 2024/)
      expect(formatted).toMatch(/2:30/)
    })
  })

  describe('formatRelativeTime', () => {
    it('should format recent times correctly', () => {
      const now = new Date()
      const oneMinuteAgo = new Date(now.getTime() - 60 * 1000)
      const oneHourAgo = new Date(now.getTime() - 60 * 60 * 1000)
      const oneDayAgo = new Date(now.getTime() - 24 * 60 * 60 * 1000)

      expect(formatRelativeTime(oneMinuteAgo)).toBe('1 minute ago')
      expect(formatRelativeTime(oneHourAgo)).toBe('1 hour ago')
      expect(formatRelativeTime(oneDayAgo)).toBe('1 day ago')
    })

    it('should handle older dates', () => {
      const oldDate = new Date('2023-01-01')
      const formatted = formatRelativeTime(oldDate)
      expect(formatted).toMatch(/Jan 1, 2023/)
    })
  })

  describe('generateId', () => {
    it('should generate unique IDs', () => {
      const id1 = generateId()
      const id2 = generateId()
      
      expect(id1).toBeDefined()
      expect(id2).toBeDefined()
      expect(id1).not.toBe(id2)
      expect(typeof id1).toBe('string')
    })
  })

  describe('capitalize', () => {
    it('should capitalize first letter', () => {
      expect(capitalize('hello')).toBe('Hello')
      expect(capitalize('WORLD')).toBe('World')
      expect(capitalize('test')).toBe('Test')
    })
  })

  describe('toTitleCase', () => {
    it('should convert to title case', () => {
      expect(toTitleCase('hello world')).toBe('Hello World')
      expect(toTitleCase('this is a test')).toBe('This Is A Test')
      expect(toTitleCase('UPPER CASE')).toBe('Upper Case')
    })
  })

  describe('truncate', () => {
    it('should truncate long strings', () => {
      expect(truncate('Hello world', 5)).toBe('Hello...')
      expect(truncate('Short', 10)).toBe('Short')
      expect(truncate('Very long string that needs truncation', 20)).toBe('Very long string t...')
    })
  })

  describe('isValidEmail', () => {
    it('should validate correct emails', () => {
      expect(isValidEmail('test@example.com')).toBe(true)
      expect(isValidEmail('user.name@domain.co.uk')).toBe(true)
      expect(isValidEmail('user+tag@example.org')).toBe(true)
    })

    it('should reject invalid emails', () => {
      expect(isValidEmail('invalid-email')).toBe(false)
      expect(isValidEmail('@example.com')).toBe(false)
      expect(isValidEmail('user@')).toBe(false)
      expect(isValidEmail('')).toBe(false)
    })
  })

  describe('isValidPhone', () => {
    it('should validate correct phone numbers', () => {
      expect(isValidPhone('1234567890')).toBe(true)
      expect(isValidPhone('+1234567890')).toBe(true)
      expect(isValidPhone('(123) 456-7890')).toBe(true)
    })

    it('should reject invalid phone numbers', () => {
      expect(isValidPhone('123')).toBe(false)
      expect(isValidPhone('abc')).toBe(false)
      expect(isValidPhone('')).toBe(false)
    })
  })

  describe('formatPhone', () => {
    it('should format phone numbers correctly', () => {
      expect(formatPhone('1234567890')).toBe('(123) 456-7890')
      expect(formatPhone('123-456-7890')).toBe('(123) 456-7890')
      expect(formatPhone('(123) 456-7890')).toBe('(123) 456-7890')
    })

    it('should handle non-standard phone numbers', () => {
      expect(formatPhone('12345')).toBe('12345')
      expect(formatPhone('abc')).toBe('abc')
    })
  })

  describe('getInitials', () => {
    it('should generate initials correctly', () => {
      expect(getInitials('John', 'Doe')).toBe('JD')
      expect(getInitials('Mary', 'Jane')).toBe('MJ')
      expect(getInitials('A', 'B')).toBe('AB')
    })
  })

  describe('sleep', () => {
    it('should sleep for specified milliseconds', async () => {
      const start = Date.now()
      await sleep(100)
      const end = Date.now()
      
      expect(end - start).toBeGreaterThanOrEqual(100)
    })
  })

  describe('deepClone', () => {
    it('should clone primitive values', () => {
      expect(deepClone(42)).toBe(42)
      expect(deepClone('hello')).toBe('hello')
      expect(deepClone(true)).toBe(true)
      expect(deepClone(null)).toBe(null)
    })

    it('should clone dates', () => {
      const original = new Date('2024-01-15')
      const cloned = deepClone(original)
      
      expect(cloned).toBeInstanceOf(Date)
      expect(cloned.getTime()).toBe(original.getTime())
      expect(cloned).not.toBe(original)
    })

    it('should clone arrays', () => {
      const original = [1, 2, { a: 3 }]
      const cloned = deepClone(original)
      
      expect(cloned).toEqual(original)
      expect(cloned).not.toBe(original)
      expect(cloned[2]).not.toBe(original[2])
    })

    it('should clone objects', () => {
      const original = { a: 1, b: { c: 2 } }
      const cloned = deepClone(original)
      
      expect(cloned).toEqual(original)
      expect(cloned).not.toBe(original)
      expect(cloned.b).not.toBe(original.b)
    })

    it('should handle nested structures', () => {
      const original = {
        a: [1, 2, { b: 3 }],
        c: { d: [4, 5] },
        e: new Date('2024-01-15'),
      }
      const cloned = deepClone(original)
      
      expect(cloned).toEqual(original)
      expect(cloned.a).not.toBe(original.a)
      expect(cloned.a[2]).not.toBe(original.a[2])
      expect(cloned.c).not.toBe(original.c)
      expect(cloned.c.d).not.toBe(original.c.d)
      expect(cloned.e).not.toBe(original.e)
      expect(cloned.e.getTime()).toBe(original.e.getTime())
    })
  })
})
