import { describe, it, expect } from 'vitest'
import { totaux, totalLigne } from './totaux.js'

describe('totaux', () => {
  it('calcule HT, TVA et TTC', () => {
    const t = totaux([
      { quantite: 2, prixUnitaireHt: 100, tauxTva: 20 },
      { quantite: 1, prixUnitaireHt: 50, tauxTva: 10 },
    ])
    expect(t).toEqual({ ht: 250, tva: 45, ttc: 295 })
  })

  it('arrondit au centime', () => {
    expect(totalLigne({ quantite: 3, prixUnitaireHt: 0.333, tauxTva: 20 })).toEqual({ ht: 1, tva: 0.2 })
  })

  it('ignore les valeurs vides', () => {
    expect(totaux([{ quantite: '', prixUnitaireHt: '', tauxTva: '' }])).toEqual({ ht: 0, tva: 0, ttc: 0 })
  })
})
