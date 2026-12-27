import { Resource } from './models';

/** One entry per screen: adding a field here updates the list and the form. */
export const RESOURCES: Record<string, Resource> = {
  etudiants: { path: 'etudiants', title: 'Étudiants', fields: [
    { name: 'matricule', label: 'Matricule', required: true },
    { name: 'nom', label: 'Nom', required: true },
    { name: 'prenom', label: 'Prénom', required: true },
    { name: 'email', label: 'Email', type: 'email', required: true },
    { name: 'telephone', label: 'Téléphone' },
    { name: 'filiere', label: 'Filière' },
    { name: 'niveau', label: 'Niveau' },
  ] },
  enseignants: { path: 'enseignants', title: 'Enseignants', fields: [
    { name: 'nom', label: 'Nom', required: true },
    { name: 'prenom', label: 'Prénom', required: true },
    { name: 'email', label: 'Email', type: 'email', required: true },
    { name: 'telephone', label: 'Téléphone' },
    { name: 'specialite', label: 'Spécialité' },
  ] },
  entreprises: { path: 'entreprises', title: 'Entreprises', fields: [
    { name: 'raisonSociale', label: 'Raison sociale', required: true },
    { name: 'adresse', label: 'Adresse' },
    { name: 'secteurActivite', label: 'Secteur' },
    { name: 'email', label: 'Email', type: 'email' },
    { name: 'telephone', label: 'Téléphone' },
    { name: 'siteWeb', label: 'Site web' },
  ] },
  stages: { path: 'stages', title: 'Stages', fields: [
    { name: 'sujet', label: 'Sujet', required: true },
    { name: 'description', label: 'Description' },
    { name: 'dateDebut', label: 'Début', type: 'date', required: true },
    { name: 'dateFin', label: 'Fin', type: 'date', required: true },
    { name: 'statut', label: 'Statut', type: 'select', required: true, source: 'statuts' },
    { name: 'etudiantId', label: 'Étudiant', type: 'select', required: true, source: 'etudiants' },
    { name: 'enseignantId', label: 'Encadrant', type: 'select', required: true, source: 'enseignants' },
    { name: 'entrepriseId', label: 'Entreprise', type: 'select', required: true, source: 'entreprises' },
  ] },
};
