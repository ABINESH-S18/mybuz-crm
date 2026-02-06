import { ComponentFixture, TestBed } from '@angular/core/testing';
import { AccountListComponent } from './account-list.component';
import { AccountService } from '../../../core/services/account.service';
import { MessageService } from 'primeng/api';
import { of, throwError } from 'rxjs';

describe('AccountListComponent', () => {
  let component: AccountListComponent;
  let fixture: ComponentFixture<AccountListComponent>;
  let accountService: jasmine.SpyObj<AccountService>;
  let messageService: jasmine.SpyObj<MessageService>;

  beforeEach(async () => {
    const accountServiceSpy = jasmine.createSpyObj('AccountService', ['getAccounts', 'deleteAccount']);
    const messageServiceSpy = jasmine.createSpyObj('MessageService', ['add']);

    await TestBed.configureTestingModule({
      imports: [AccountListComponent],
      providers: [
        { provide: AccountService, useValue: accountServiceSpy },
        { provide: MessageService, useValue: messageServiceSpy }
      ]
    }).compileComponents();

    accountService = TestBed.inject(AccountService) as jasmine.SpyObj<AccountService>;
    messageService = TestBed.inject(MessageService) as jasmine.SpyObj<MessageService>;

    fixture = TestBed.createComponent(AccountListComponent);
    component = fixture.componentInstance;
  });

  it('should create', () => {
    expect(component).toBeTruthy();
  });

  it('should load accounts on init', () => {
    // Given
    const accounts = [
      { id: '1', name: 'Account 1', website: 'https://account1.com' },
      { id: '2', name: 'Account 2', website: 'https://account2.com' }
    ];
    accountService.getAccounts.and.returnValue(of(accounts));

    // When
    component.ngOnInit();

    // Then
    expect(accountService.getAccounts).toHaveBeenCalled();
    expect(component.accounts).toEqual(accounts);
    expect(component.loading).toBeFalse();
  });

  it('should handle error when loading accounts fails', () => {
    // Given
    const error = new Error('Failed to load accounts');
    accountService.getAccounts.and.returnValue(throwError(() => error));

    // When
    component.ngOnInit();

    // Then
    expect(messageService.add).toHaveBeenCalledWith(
      jasmine.objectContaining({
        severity: 'error',
        summary: 'Error'
      })
    );
  });

  it('should delete account when confirmed', () => {
    // Given
    const accountId = '123';
    accountService.deleteAccount.and.returnValue(of(void 0));
    spyOn(window, 'confirm').and.returnValue(true);

    // When
    component.deleteAccount(accountId);

    // Then
    expect(accountService.deleteAccount).toHaveBeenCalledWith(accountId);
    expect(messageService.add).toHaveBeenCalledWith(
      jasmine.objectContaining({
        severity: 'success',
        summary: 'Success'
      })
    );
  });

  it('should not delete account when not confirmed', () => {
    // Given
    const accountId = '123';
    spyOn(window, 'confirm').and.returnValue(false);

    // When
    component.deleteAccount(accountId);

    // Then
    expect(accountService.deleteAccount).not.toHaveBeenCalled();
  });
});


