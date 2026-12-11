import { Component, HostListener } from '@angular/core';
import { ViewportScroller } from '@angular/common';
import { NgbCollapse } from '@ng-bootstrap/ng-bootstrap';
import { AuthService } from '../../services/auth/auth.service';
import { Router } from '@angular/router';

@Component({
  selector: 'app-navbar',
  templateUrl: './navbar.component.html',
  styleUrls: ['./navbar.component.css']
})
export class NavbarComponent {
  isCollapsed = true;
  isScrolled = false;

  constructor(private viewportScroller: ViewportScroller, public auth: AuthService, public router: Router) {}

  logout(): void { this.auth.logout(); this.router.navigate(['/']); }

  @HostListener('window:scroll', [])
  onWindowScroll() {
    this.isScrolled = window.scrollY > 50;
  }

  scrollTo(elementId: string): void {
    this.isCollapsed = true;
    this.viewportScroller.scrollToAnchor(elementId);
  }
}
