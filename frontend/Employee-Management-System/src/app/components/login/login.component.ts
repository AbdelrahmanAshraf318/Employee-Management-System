import { Component, OnInit } from '@angular/core';

import { HttpClient, HttpParams, HttpHeaders } from '@angular/common/http';
import { AuthService } from '../../services/auth/auth.service';
import { Route, Router } from '@angular/router';
import { ActivatedRoute } from '@angular/router';

@Component({
  selector: 'app-login',
  templateUrl: './login.component.html',
  styleUrls: ['./login.component.css']
})
export class LoginComponent implements OnInit {
  
  errorMsg: string = '';
  showPassword = false;

  loginData = {
    username: '',
    password: ''
  }

  constructor(private authService: AuthService, 
    private router: Router, private http: HttpClient, private route: ActivatedRoute
  ) { }

  ngOnInit(): void {
    if (this.route.snapshot.queryParamMap.get('restricted') === 'true') {
      this.errorMsg = 'Your account does not have manager or admin access to this workspace.';
    }
  }

  togglePasswordVisibility() {
    this.showPassword = !this.showPassword;
    const passwordField = document.getElementById('password') as HTMLInputElement;
    passwordField.type = this.showPassword ? 'text' : 'password';
}

  login(): void
  {
    this.authService.login(this.loginData).subscribe({
      next: (res) => {
        this.authService.saveToken(res.token);
        this.router.navigate(['/dashboard']);
      },
      error: (err) => {
        this.errorMsg = err.status === 401 ? 'That username and password do not match.' : (err.error?.message || 'Unable to sign in right now. Please try again.');
      }
    }) 
  }

}
