import { Injectable } from '@angular/core';
import { HttpClient } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Language, Translation, TranslationBundle } from '../models/i18n.model';

@Injectable({
  providedIn: 'root'
})
export class I18nService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  // Languages
  getAllLanguages(): Observable<Language[]> {
    return this.http.get<Language[]>(`${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}`);
  }

  getActiveLanguages(): Observable<Language[]> {
    return this.http.get<Language[]>(`${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}/active`);
  }

  getDefaultLanguage(): Observable<Language> {
    return this.http.get<Language>(`${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}/default`);
  }

  getLanguageByCode(code: string): Observable<Language> {
    return this.http.get<Language>(`${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}/code/${code}`);
  }

  createLanguage(language: Language): Observable<Language> {
    return this.http.post<Language>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}`,
      language
    );
  }

  updateLanguage(id: string, language: Partial<Language>): Observable<Language> {
    return this.http.put<Language>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}/${id}`,
      language
    );
  }

  deleteLanguage(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.languages}/${id}`
    );
  }

  // Translations
  getTranslationBundle(languageCode: string): Observable<TranslationBundle> {
    return this.http.get<TranslationBundle>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/bundle/${languageCode}`
    );
  }

  getTranslationBundleByModule(languageCode: string, module: string): Observable<TranslationBundle> {
    return this.http.get<TranslationBundle>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/bundle/${languageCode}/module/${module}`
    );
  }

  getTranslationsByLanguage(languageCode: string): Observable<Translation[]> {
    return this.http.get<Translation[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/language/${languageCode}`
    );
  }

  getTranslationsByLanguageAndModule(languageCode: string, module: string): Observable<Translation[]> {
    return this.http.get<Translation[]>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/language/${languageCode}/module/${module}`
    );
  }

  getTranslation(languageCode: string, translationKey: string): Observable<Translation> {
    return this.http.get<Translation>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/language/${languageCode}/key/${translationKey}`
    );
  }

  createTranslation(translation: Translation): Observable<Translation> {
    return this.http.post<Translation>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}`,
      translation
    );
  }

  updateTranslation(id: string, translation: Partial<Translation>): Observable<Translation> {
    return this.http.put<Translation>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/${id}`,
      translation
    );
  }

  deleteTranslation(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/${id}`
    );
  }

  bulkCreateTranslations(languageCode: string, translations: { [key: string]: string }, module?: string): Observable<void> {
    const params = module ? { module } : undefined;
    return this.http.post<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.i18n.translations}/bulk/${languageCode}`,
      translations,
      { params: params ?? {} }
    );
  }
}


