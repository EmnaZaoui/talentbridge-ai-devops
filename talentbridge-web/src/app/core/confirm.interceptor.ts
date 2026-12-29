import { HttpErrorResponse, HttpInterceptorFn } from '@angular/common/http';
import { inject } from '@angular/core';
import { from, switchMap, throwError } from 'rxjs';
import { ConfirmService } from './confirm.service';

type Rule = [method: string, url: RegExp, title: string, message: string, danger?: boolean];

const RULES: Rule[] = [
  ['POST', /\/cvs$/, 'Ajouter ce CV', 'Le fichier sera enregistré sur votre compte.'],
  ['DELETE', /\/cvs\/\d+$/, 'Supprimer le CV', 'Cette suppression est définitive.', true],
  ['POST', /\/recruitment\/applications$/, 'Envoyer la candidature', 'L’entreprise recevra votre profil et votre CV.'],
  ['PUT', /\/recruitment\/profile$/, 'Enregistrer le profil', 'Vos informations seront mises à jour.'],
  ['POST', /\/jobs\/offers$/, 'Créer l’offre', 'Elle sera enregistrée en brouillon.'],
  ['PUT', /\/jobs\/offers\/\d+$/, 'Modifier l’offre', 'Les changements seront enregistrés.'],
  ['PATCH', /\/publish$/, 'Publier l’offre', 'Elle sera visible par les candidats.'],
  ['PATCH', /\/archive$/, 'Archiver l’offre', 'Les candidatures seront fermées. Vous pourrez la restaurer.', true],
  ['PATCH', /\/restore$/, 'Restaurer l’offre', 'L’offre retrouvera son état précédent.'],
  ['DELETE', /\/jobs\/offers\/\d+$/, 'Supprimer le brouillon', 'Cette suppression est définitive.', true],
  ['PATCH', /\/applications\/\d+\/status$/, 'Changer le statut', 'Le candidat verra ce nouveau statut. Cette étape est irréversible.'],
  ['POST', /\/comments$/, 'Publier le commentaire', 'Il sera visible par les recruteurs de votre entreprise.'],
  ['POST', /\/interviews$/, 'Planifier l’entretien', 'Le candidat le verra dans son suivi.'],
  ['PATCH', /\/interviews\/\d+$/, 'Mettre à jour l’entretien', 'Le statut de l’entretien sera modifié.'],
  ['POST', /\/analyze$/, 'Lancer l’analyse IA', 'Elle peut prendre plusieurs minutes.'],
  ['POST', /\/users\/me\/company$/, 'Créer l’entreprise', 'Votre espace entreprise sera créé.'],
  ['PUT', /\/companies\/me$/, 'Modifier l’entreprise', 'Les informations seront mises à jour.'],
  ['POST', /\/users\/colleagues$/, 'Ajouter un recruteur', 'Il aura accès aux données de votre entreprise.'],
  ['PUT', /\/users\/me$/, 'Modifier le compte', 'Vos coordonnées seront mises à jour.'],
  ['PUT', /\/users\/me\/password$/, 'Changer le mot de passe', 'Utilisez le nouveau à la prochaine connexion.'],
  ['PATCH', /\/users\/\d+\/enabled/, 'Modifier l’accès', 'L’accès de ce compte sera changé.', true],
  ['DELETE', /\/ai\/chat\//, 'Nouvelle conversation', 'La mémoire de cette discussion sera effacée.', true]
];

export const confirmInterceptor: HttpInterceptorFn = (req, next) => {
  const rule = RULES.find(([method, url]) => method === req.method && url.test(req.url));
  if (!rule) return next(req);
  const [, , title, message, danger] = rule;
  return from(inject(ConfirmService).ask({ title, message, danger })).pipe(
    switchMap(ok => ok ? next(req)
      : throwError(() => new HttpErrorResponse({ error: { detail: 'Action annulée' } }))));
};
