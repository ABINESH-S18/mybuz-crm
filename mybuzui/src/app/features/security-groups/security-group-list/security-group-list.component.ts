import { Component, OnInit } from '@angular/core';
import { CommonModule } from '@angular/common';
import { FormsModule } from '@angular/forms';
import { SecurityGroupService } from '../../../core/services/security-group.service';
import { ACLService } from '../../../core/services/acl.service';
import { SecurityGroup, ACLRule, AccessLevel } from '../../../core/models/security-group.model';
import { MessageService } from 'primeng/api';
import { TableModule } from 'primeng/table';
import { ButtonModule } from 'primeng/button';
import { DialogModule } from 'primeng/dialog';
import { InputTextModule } from 'primeng/inputtext';
import { TextareaModule } from 'primeng/textarea';
import { SelectModule } from 'primeng/select';
import { InputNumberModule } from 'primeng/inputnumber';
import { CheckboxModule } from 'primeng/checkbox';
import { TooltipModule } from 'primeng/tooltip';
import { ToastModule } from 'primeng/toast';

@Component({
  selector: 'app-security-group-list',
  standalone: true,
  imports: [
    CommonModule,
    FormsModule,
    TableModule,
    ButtonModule,
    DialogModule,
    InputTextModule,
    TextareaModule,
    SelectModule,
    InputNumberModule,
    CheckboxModule,
    TooltipModule,
    ToastModule
  ],
  templateUrl: './security-group-list.component.html',
  styleUrls: ['./security-group-list.component.scss'],
  providers: [MessageService]
})
export class SecurityGroupListComponent implements OnInit {
  securityGroups: SecurityGroup[] = [];
  loading = false;
  displayGroupDialog = false;
  displayRuleDialog = false;
  displayUsersDialog = false;
  selectedGroup?: SecurityGroup;
  selectedRule?: ACLRule;
  selectedGroupForUsers?: SecurityGroup;
  aclRules: ACLRule[] = [];
  
  entityTypes: string[] = ['Account', 'Contact', 'Lead', 'Opportunity', 'Case', 'Product', 'Quote', 'Invoice'];
  resourceTypes: string[] = ['record', 'field', 'action', 'report', 'dashboard'];
  accessLevels = Object.values(AccessLevel);
  entityTypeOptions = this.entityTypes.map(value => ({ label: value, value }));
  resourceTypeOptions = this.resourceTypes.map(value => ({ label: value, value }));
  accessLevelOptions = this.accessLevels.map(value => ({ label: value, value }));

  constructor(
    private securityGroupService: SecurityGroupService,
    private aclService: ACLService,
    private messageService: MessageService
  ) {}

  ngOnInit(): void {
    this.loadSecurityGroups();
  }

  loadSecurityGroups(): void {
    this.loading = true;
    this.securityGroupService.getAllSecurityGroups().subscribe({
      next: (groups) => {
        this.securityGroups = groups;
        this.loading = false;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load security groups'
        });
        this.loading = false;
      }
    });
  }

  createGroup(): void {
    this.selectedGroup = {
      groupName: '',
      description: '',
      isActive: true,
      isSystem: false
    };
    this.displayGroupDialog = true;
  }

  editGroup(group: SecurityGroup): void {
    this.securityGroupService.getSecurityGroupById(group.id!).subscribe({
      next: (fullGroup) => {
        this.selectedGroup = fullGroup;
        this.aclRules = fullGroup.aclRules || [];
        this.displayGroupDialog = true;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load security group details'
        });
      }
    });
  }

  deleteGroup(group: SecurityGroup): void {
    if (!group.id) return;
    
    if (group.isSystem) {
      this.messageService.add({
        severity: 'warn',
        summary: 'Warning',
        detail: 'System security groups cannot be deleted'
      });
      return;
    }
    
    if (confirm(`Are you sure you want to delete "${group.groupName}"?`)) {
      this.securityGroupService.deleteSecurityGroup(group.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Security group deleted successfully'
          });
          this.loadSecurityGroups();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to delete security group'
          });
        }
      });
    }
  }

  saveGroup(): void {
    if (!this.selectedGroup) return;

    const group = { ...this.selectedGroup };
    
    if (group.id) {
      this.securityGroupService.updateSecurityGroup(group.id, group).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Security group updated successfully'
          });
          this.displayGroupDialog = false;
          this.loadSecurityGroups();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update security group'
          });
        }
      });
    } else {
      this.securityGroupService.createSecurityGroup(group).subscribe({
        next: (created) => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'Security group created successfully'
          });
          this.displayGroupDialog = false;
          this.loadSecurityGroups();
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create security group'
          });
        }
      });
    }
  }

  openRulesDialog(group: SecurityGroup): void {
    this.selectedGroup = group;
    this.loadACLRules(group.id!);
    this.displayRuleDialog = true;
  }

  loadACLRules(groupId: string): void {
    this.aclService.getACLRulesBySecurityGroup(groupId).subscribe({
      next: (rules) => {
        this.aclRules = rules;
      },
      error: (err) => {
        this.messageService.add({
          severity: 'error',
          summary: 'Error',
          detail: 'Failed to load ACL rules'
        });
      }
    });
  }

  createRule(): void {
    if (!this.selectedGroup?.id) return;
    
    this.selectedRule = {
      securityGroupId: this.selectedGroup.id,
      entityType: '',
      resourceType: 'record',
      accessLevel: AccessLevel.READ,
      priority: 0,
      isActive: true
    };
    this.displayRuleDialog = true;
  }

  editRule(rule: ACLRule): void {
    this.selectedRule = { ...rule };
    this.displayRuleDialog = true;
  }

  deleteRule(rule: ACLRule): void {
    if (!rule.id) return;
    
    if (confirm('Are you sure you want to delete this ACL rule?')) {
      this.aclService.deleteACLRule(rule.id).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'ACL rule deleted successfully'
          });
          this.loadACLRules(this.selectedGroup!.id!);
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: 'Failed to delete ACL rule'
          });
        }
      });
    }
  }

  saveRule(): void {
    if (!this.selectedRule || !this.selectedGroup?.id) return;

    const rule = { ...this.selectedRule };
    rule.securityGroupId = this.selectedGroup.id;
    
    if (rule.id) {
      this.aclService.updateACLRule(rule.id, rule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'ACL rule updated successfully'
          });
          this.selectedRule = undefined;
        this.displayRuleDialog = false;
          this.loadACLRules(this.selectedGroup!.id!);
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to update ACL rule'
          });
        }
      });
    } else {
      this.aclService.createACLRule(rule).subscribe({
        next: () => {
          this.messageService.add({
            severity: 'success',
            summary: 'Success',
            detail: 'ACL rule created successfully'
          });
          this.selectedRule = undefined;
        this.displayRuleDialog = false;
          this.loadACLRules(this.selectedGroup!.id!);
        },
        error: (err) => {
          this.messageService.add({
            severity: 'error',
            summary: 'Error',
            detail: err.error?.message || 'Failed to create ACL rule'
          });
        }
      });
    }
  }

  openUsersDialog(group: SecurityGroup): void {
    this.selectedGroupForUsers = group;
    this.displayUsersDialog = true;
  }

  getAccessLevelLabel(level: AccessLevel): string {
    return level;
  }
}


