export type TimetablePreviewRow = {
  number: string
  name: string
  from: string
  to: string
  departure: string
  arrival: string
  duration: string
  days: string
}

/**
 * Illustrative preview records only.
 * Not live data and not claimed as real/current schedules.
 * Replace with a verified backend/API data source before production use.
 */
export const timetablePreviewRows: TimetablePreviewRow[] = [
  { number: '12627', name: 'Karnataka Express (Preview)', from: 'SBC', to: 'NDLS', departure: '19:20', arrival: '05:30', duration: '34h 10m', days: 'Daily' },
  { number: '12951', name: 'Mumbai Rajdhani (Preview)', from: 'MMCT', to: 'NDLS', departure: '17:24', arrival: '08:32', duration: '15h 08m', days: 'Daily' },
  { number: '12245', name: 'Howrah Duronto (Preview)', from: 'YPR', to: 'HWH', departure: '11:00', arrival: '16:00', duration: '29h 00m', days: 'Mon, Thu' },
  { number: '22691', name: 'Rajdhani Express (Preview)', from: 'SBC', to: 'NZM', departure: '20:00', arrival: '05:55', duration: '33h 55m', days: 'Daily' },
]

export const STATION_SUGGESTIONS = [
  'SBC - KSR Bengaluru',
  'MAS - MGR Chennai Central',
  'NDLS - New Delhi',
  'MMCT - Mumbai Central',
  'BCT - Mumbai Central (BCT)',
  'HWH - Howrah Junction',
  'YPR - Yesvantpur Junction',
  'PUNE - Pune Junction',
  'ADI - Ahmedabad Junction',
  'JP - Jaipur Junction',
  'LKO - Lucknow NR',
  'BPL - Bhopal Junction',
  'GHY - Guwahati',
  'TVC - Thiruvananthapuram Central',
  'SEC - Secunderabad Junction',
]
