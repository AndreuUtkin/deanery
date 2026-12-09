-- ============================================================
-- «Деканат» — добавление физических FOREIGN KEY в PostgreSQL
-- Логические связи (по @JoinColumn сущностей Jmix) -> реальные FK,
-- чтобы pgAdmin «ERD For Database» рисовал связи.
-- Идемпотентно: повторный запуск безопасен.
-- ============================================================

DO $$
BEGIN
-- STUDENT.GROUP_ID -> STUDENT_GROUP.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_student_group') THEN
  ALTER TABLE public.student
    ADD CONSTRAINT fk_student_group FOREIGN KEY (group_id)
    REFERENCES public.student_group(id);
END IF;

-- GRADE.STUDENT_ID -> STUDENT.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_grade_student') THEN
  ALTER TABLE public.grade
    ADD CONSTRAINT fk_grade_student FOREIGN KEY (student_id)
    REFERENCES public.student(id);
END IF;

-- GRADE.DISCIPLINE_ID -> DISCIPLINE.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_grade_discipline') THEN
  ALTER TABLE public.grade
    ADD CONSTRAINT fk_grade_discipline FOREIGN KEY (discipline_id)
    REFERENCES public.discipline(id);
END IF;

-- COURSE_WORK.STUDENT_ID -> STUDENT.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_course_work_student') THEN
  ALTER TABLE public.course_work
    ADD CONSTRAINT fk_course_work_student FOREIGN KEY (student_id)
    REFERENCES public.student(id);
END IF;

-- COURSE_WORK.DISCIPLINE_ID -> DISCIPLINE.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_course_work_discipline') THEN
  ALTER TABLE public.course_work
    ADD CONSTRAINT fk_course_work_discipline FOREIGN KEY (discipline_id)
    REFERENCES public.discipline(id);
END IF;

-- EXAM.DISCIPLINE_ID -> DISCIPLINE.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_exam_discipline') THEN
  ALTER TABLE public.exam
    ADD CONSTRAINT fk_exam_discipline FOREIGN KEY (discipline_id)
    REFERENCES public.discipline(id);
END IF;

-- EXAM.GROUP_ID -> STUDENT_GROUP.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_exam_group') THEN
  ALTER TABLE public.exam
    ADD CONSTRAINT fk_exam_group FOREIGN KEY (group_id)
    REFERENCES public.student_group(id);
END IF;

-- EXAM.CALENDAR_EVENT_ID -> CALENDAR_EVENT.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_exam_on_calendar_event') THEN
  ALTER TABLE public.exam
    ADD CONSTRAINT fk_exam_on_calendar_event FOREIGN KEY (calendar_event_id)
    REFERENCES public.calendar_event(id);
END IF;

-- DEBT.STUDENT_ID -> STUDENT.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_debt_student') THEN
  ALTER TABLE public.debt
    ADD CONSTRAINT fk_debt_student FOREIGN KEY (student_id)
    REFERENCES public.student(id);
END IF;

-- DEBT.DISCIPLINE_ID -> DISCIPLINE.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_debt_discipline') THEN
  ALTER TABLE public.debt
    ADD CONSTRAINT fk_debt_discipline FOREIGN KEY (discipline_id)
    REFERENCES public.discipline(id);
END IF;

-- CALENDAR_EVENT.GROUP_ID -> STUDENT_GROUP.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_calendar_event_group') THEN
  ALTER TABLE public.calendar_event
    ADD CONSTRAINT fk_calendar_event_group FOREIGN KEY (group_id)
    REFERENCES public.student_group(id);
END IF;

-- CALENDAR_EVENT.DISCIPLINE_ID -> DISCIPLINE.ID
IF NOT EXISTS (SELECT 1 FROM pg_constraint WHERE conname = 'fk_calendar_event_discipline') THEN
  ALTER TABLE public.calendar_event
    ADD CONSTRAINT fk_calendar_event_discipline FOREIGN KEY (discipline_id)
    REFERENCES public.discipline(id);
END IF;
END $$;
