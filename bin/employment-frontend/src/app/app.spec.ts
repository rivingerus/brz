import { TestBed } from '@angular/core/testing';
import { provideRouter } from '@angular/router';
import { describe, beforeEach, it, expect } from 'vitest';
import { App } from './app';
describe('App', () => {
    beforeEach(async () => {
        // Router-Direktiven benötigen einen Router im Testkontext.
        await TestBed.configureTestingModule({ imports: [App], providers: [provideRouter([])] }).compileComponents();
    });
    it('renders application title', () => {
        const fixture = TestBed.createComponent(App);
        fixture.detectChanges();
        expect(fixture.nativeElement.querySelector('h1')?.textContent).toContain('Employment Manager');
    });
});
