--
-- PostgreSQL database dump
--

\restrict 80nEfFgbztuuJsjlp9Qe3LUWsn4awhaMMuQct7BvZopvedefCF6M8a7hmGPjkVx

-- Dumped from database version 18.6 (Ubuntu 18.6-0ubuntu0.26.04.1)
-- Dumped by pg_dump version 18.6 (Ubuntu 18.6-0ubuntu0.26.04.1)

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: faculty; Type: TABLE; Schema: public; Owner: student
--

CREATE TABLE public.faculty (
    id bigint NOT NULL,
    color character varying(255),
    name character varying(255)
);


ALTER TABLE public.faculty OWNER TO student;

--
-- Name: faculty_seq; Type: SEQUENCE; Schema: public; Owner: student
--

CREATE SEQUENCE public.faculty_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.faculty_seq OWNER TO student;

--
-- Name: student; Type: TABLE; Schema: public; Owner: student
--

CREATE TABLE public.student (
    id bigint NOT NULL,
    age integer NOT NULL,
    name character varying(255),
    faculty_id bigint
);


ALTER TABLE public.student OWNER TO student;

--
-- Name: student_seq; Type: SEQUENCE; Schema: public; Owner: student
--

CREATE SEQUENCE public.student_seq
    START WITH 1
    INCREMENT BY 50
    NO MINVALUE
    NO MAXVALUE
    CACHE 1;


ALTER SEQUENCE public.student_seq OWNER TO student;

--
-- Data for Name: faculty; Type: TABLE DATA; Schema: public; Owner: student
--

INSERT INTO public.faculty VALUES (1, 'красный', 'Гриффиндор');
INSERT INTO public.faculty VALUES (2, 'зелёный', 'Слизерин');
INSERT INTO public.faculty VALUES (3, 'синий', 'Когтевран');
INSERT INTO public.faculty VALUES (4, 'жёлтый', 'Пуффендуй');


--
-- Data for Name: student; Type: TABLE DATA; Schema: public; Owner: student
--

INSERT INTO public.student VALUES (1, 17, 'Гарри Поттер', 1);
INSERT INTO public.student VALUES (2, 16, 'Гермиона Грейнджер', 1);
INSERT INTO public.student VALUES (3, 17, 'Рон Уизли', 1);
INSERT INTO public.student VALUES (4, 16, 'Драко Малфой', 2);
INSERT INTO public.student VALUES (5, 16, 'Панси Паркинсон', 2);
INSERT INTO public.student VALUES (6, 15, 'Луна Лавгуд', 3);
INSERT INTO public.student VALUES (7, 16, 'Невилл Долгопупс', 4);
INSERT INTO public.student VALUES (8, 17, 'Чжоу Чанг', 3);
INSERT INTO public.student VALUES (9, 18, 'Оливер Вуд', 1);
INSERT INTO public.student VALUES (10, 17, 'Седрик Диггори', 4);


--
-- Name: faculty_seq; Type: SEQUENCE SET; Schema: public; Owner: student
--

SELECT pg_catalog.setval('public.faculty_seq', 51, true);


--
-- Name: student_seq; Type: SEQUENCE SET; Schema: public; Owner: student
--

SELECT pg_catalog.setval('public.student_seq', 51, true);


--
-- Name: faculty faculty_pkey; Type: CONSTRAINT; Schema: public; Owner: student
--

ALTER TABLE ONLY public.faculty
    ADD CONSTRAINT faculty_pkey PRIMARY KEY (id);


--
-- Name: student student_pkey; Type: CONSTRAINT; Schema: public; Owner: student
--

ALTER TABLE ONLY public.student
    ADD CONSTRAINT student_pkey PRIMARY KEY (id);


--
-- Name: student fk6geq7tnjed7u4hvgv1ac6lyh; Type: FK CONSTRAINT; Schema: public; Owner: student
--

ALTER TABLE ONLY public.student
    ADD CONSTRAINT fk6geq7tnjed7u4hvgv1ac6lyh FOREIGN KEY (faculty_id) REFERENCES public.faculty(id);


--
-- PostgreSQL database dump complete
--

\unrestrict 80nEfFgbztuuJsjlp9Qe3LUWsn4awhaMMuQct7BvZopvedefCF6M8a7hmGPjkVx

