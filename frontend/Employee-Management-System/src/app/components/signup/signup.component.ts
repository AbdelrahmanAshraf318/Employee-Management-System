import { Component, OnInit } from '@angular/core';
import { FormBuilder, FormGroup, Validators } from '@angular/forms';
import { Router } from '@angular/router';
import { AuthService } from '../../services/auth/auth.service';

@Component({ selector: 'app-signup', templateUrl: './signup.component.html', styleUrls: ['./signup.component.css'] })
export class SignupComponent implements OnInit {
  form!: FormGroup;
  showPassword = false;
  errorMessage = '';
  saving = false;

  constructor(private fb: FormBuilder, private router: Router, private authService: AuthService) {}

  ngOnInit(): void {
    this.form = this.fb.group({
      fullName: ['', [Validators.required, Validators.minLength(4)]],
      email: ['', [Validators.required, Validators.email]],
      username: ['', [Validators.required, Validators.minLength(6)]],
      password: ['', [Validators.required, Validators.minLength(8)]]
    });
  }

  register(): void {
    if (this.form.invalid || this.saving) { this.form.markAllAsTouched(); return; }
    this.saving = true;
    this.authService.register(this.form.value).subscribe({
      next: response => { this.authService.saveToken(response.token); this.router.navigate(['/dashboard']); },
      error: err => { this.errorMessage = err.error?.message || 'Account creation failed. Check whether the email or username is already registered.'; this.saving = false; }
    });
  }
}
