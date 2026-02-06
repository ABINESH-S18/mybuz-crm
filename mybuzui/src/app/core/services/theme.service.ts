import { Injectable } from '@angular/core';
import { HttpClient, HttpParams } from '@angular/common/http';
import { Observable } from 'rxjs';
import { API_CONFIG } from '../config/api.config';
import { Theme, UserTheme } from '../models/theme.model';

@Injectable({
  providedIn: 'root'
})
export class ThemeService {
  private readonly apiUrl = API_CONFIG.baseUrl;

  constructor(private http: HttpClient) {}

  getAllThemes(): Observable<Theme[]> {
    return this.http.get<Theme[]>(`${this.apiUrl}${API_CONFIG.endpoints.themes.base}`);
  }

  getActiveThemes(): Observable<Theme[]> {
    return this.http.get<Theme[]>(`${this.apiUrl}${API_CONFIG.endpoints.themes.active}`);
  }

  getThemeById(id: string): Observable<Theme> {
    return this.http.get<Theme>(`${this.apiUrl}${API_CONFIG.endpoints.themes.base}/${id}`);
  }

  createTheme(theme: Theme): Observable<Theme> {
    return this.http.post<Theme>(
      `${this.apiUrl}${API_CONFIG.endpoints.themes.base}`,
      theme
    );
  }

  updateTheme(id: string, theme: Partial<Theme>): Observable<Theme> {
    return this.http.put<Theme>(
      `${this.apiUrl}${API_CONFIG.endpoints.themes.base}/${id}`,
      theme
    );
  }

  deleteTheme(id: string): Observable<void> {
    return this.http.delete<void>(
      `${this.apiUrl}${API_CONFIG.endpoints.themes.base}/${id}`
    );
  }

  getUserTheme(userId: string): Observable<UserTheme> {
    return this.http.get<UserTheme>(
      `${this.apiUrl}${API_CONFIG.endpoints.themes.user}/${userId}`
    );
  }

  setUserTheme(userId: string, themeId: string, customOverrides?: { [key: string]: any }): Observable<UserTheme> {
    const params = new HttpParams().set('themeId', themeId);
    return this.http.post<UserTheme>(
      `${this.apiUrl}${API_CONFIG.endpoints.themes.user}/${userId}`,
      customOverrides || {},
      { params }
    );
  }

  applyTheme(theme: Theme): void {
    if (!theme) return;
    
    const root = document.documentElement;
    
    if (theme.primaryColor) {
      root.style.setProperty('--primary-color', theme.primaryColor);
    }
    if (theme.secondaryColor) {
      root.style.setProperty('--secondary-color', theme.secondaryColor);
    }
    if (theme.accentColor) {
      root.style.setProperty('--accent-color', theme.accentColor);
    }
    if (theme.backgroundColor) {
      root.style.setProperty('--background-color', theme.backgroundColor);
    }
    if (theme.textColor) {
      root.style.setProperty('--text-color', theme.textColor);
    }
    if (theme.borderColor) {
      root.style.setProperty('--border-color', theme.borderColor);
    }
    if (theme.fontFamily) {
      root.style.setProperty('--font-family', theme.fontFamily);
    }
    if (theme.fontSize) {
      root.style.setProperty('--font-size', theme.fontSize);
    }
    if (theme.borderRadius) {
      root.style.setProperty('--border-radius', theme.borderRadius);
    }
    if (theme.spacingUnit) {
      root.style.setProperty('--spacing-unit', theme.spacingUnit);
    }
    
    // Apply custom CSS
    if (theme.customCss) {
      let styleElement = document.getElementById('custom-theme-style');
      if (!styleElement) {
        styleElement = document.createElement('style');
        styleElement.id = 'custom-theme-style';
        document.head.appendChild(styleElement);
      }
      styleElement.textContent = theme.customCss;
    }
    
    // Update logo and favicon
    if (theme.logoUrl) {
      const logo = document.querySelector('img[alt="Logo"]') as HTMLImageElement;
      if (logo) {
        logo.src = theme.logoUrl;
      }
    }
    
    if (theme.faviconUrl) {
      let favicon = document.querySelector('link[rel="icon"]') as HTMLLinkElement;
      if (!favicon) {
        favicon = document.createElement('link');
        favicon.rel = 'icon';
        document.head.appendChild(favicon);
      }
      favicon.href = theme.faviconUrl;
    }
  }
}


