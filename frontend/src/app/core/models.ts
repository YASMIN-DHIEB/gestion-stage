export type Statut = 'EN_ATTENTE' | 'EN_COURS' | 'TERMINE' | 'ANNULE';

export const LABELS: Record<Statut, string> = {
  EN_ATTENTE: 'En attente', EN_COURS: 'En cours', TERMINE: 'Terminé', ANNULE: 'Annulé',
};

export interface Item { id: number; [key: string]: string | number | null; }

export interface Stats { total: number; sansEnseignant: number; parStatut: Record<Statut, number>; }

export interface Field {
  name: string;
  label: string;
  type?: 'text' | 'email' | 'date' | 'select';
  required?: boolean;
  source?: 'statuts' | 'etudiants' | 'enseignants' | 'entreprises';
}

export interface Resource { path: string; title: string; fields: Field[]; }
