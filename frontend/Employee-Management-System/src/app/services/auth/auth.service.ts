import { HttpClient } from '@angular/common/http';
import { Injectable } from '@angular/core';
import { Router } from '@angular/router';
import { map, Observable } from 'rxjs';

@Injectable({
  providedIn: 'root'
})
export class AuthService {

  private apiUrl = 'http://localhost:8080/user';

  private baseUrl = 'http://localhost:8080';

  constructor(private http: HttpClient) { }

  checkEmailAvailability(email: string): Observable<boolean> {
    return this.http.get<{ available: boolean }>(
      `${this.apiUrl}/check-email?email=${encodeURIComponent(email)}`
    ).pipe(
      map(response => response.available)
    );
  }

  checkUsernameAvailability(username: string): Observable<boolean> {
    return this.http.get<{ available: boolean }>(
      `${this.apiUrl}/check-username?username=${encodeURIComponent(username)}`
    ).pipe(
      map(response => response.available)
    );
  }

  login(userData: { username: string; password: string }): Observable<{ token: string }> {
    return this.http.post(`${this.apiUrl}/login`, userData, { observe: 'response' }).pipe(
      map(response => {
        const authorization = response.headers.get('Authorization') || '';
        const token = authorization.replace(/^Bearer\s+/i, '') || (response.body as any)?.token;
        if (!token) throw new Error('The server did not return an authentication token.');
        return { token };
      })
    );
  }

  saveToken(token : string): void
  {
    localStorage.setItem('token', token);
  }

  getToken() : string | null
  {
    return localStorage.getItem('token');
  }

  isLoggedIn() : boolean
  {
    return this.getToken() != null;
  }

  getRole(): string | null {
    const token = this.getToken();
    if (!token) return null;
    try {
      const encoded = token.split('.')[1].replace(/-/g, '+').replace(/_/g, '/');
      const payload = JSON.parse(atob(encoded.padEnd(Math.ceil(encoded.length / 4) * 4, '=')));
      return payload.role || null;
    } catch { return null; }
  }

  hasManagementAccess(): boolean {
    return ['ADMIN', 'MANAGER'].includes(this.getRole() || '');
  }

  logout() : void
  {
    localStorage.removeItem('token');
  }

  getCompanyIdByName(company_name: string): Observable<string>
  {
    return this.http.get<string>(`${this.baseUrl}/api/companies/${encodeURIComponent(company_name)}/company`);
  }


  register(userData: any): Observable<any> 
  {
    return this.http.post(`${this.apiUrl}/register`, userData); 
  }



  fetchUser(): Observable<any>{
    return this.http.get(this.baseUrl + '/user');
  }
}
